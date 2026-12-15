package ua.ztu.mapz.tempometrics.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TempoMetricsInvariantsTest {

    @Test
    @DisplayName("Інваріант БП2 (Z/VDM-SL): fullTime > 0 та gates.size() <= 8")
    void resultMeasurementBoundsInvariant() {
        UUID sid = UUID.randomUUID();
        UUID pid = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> new Result(UUID.randomUUID(), sid, pid, BigDecimal.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Result(UUID.randomUUID(), sid, pid, new BigDecimal("-1.2"), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Result(UUID.randomUUID(), sid, pid, new BigDecimal("4.0"),
                        List.of(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE)));
    }

    @Test
    @DisplayName("Інваріант БП5 (Alloy DistinctTimesInSession): рівно один isBest при однаковому часі")
    void uniqueIsBestEvenOnTie() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        TrainingSession s = new TrainingSession(UUID.randomUUID(), teamId, "Sprint 30m", new SyncManager(new LocalStore(), true));
        s.fire(SessionEvent.SCHEDULE);
        s.fire(SessionEvent.START);
        s.fire(SessionEvent.ON_SENSOR_READY);

        s.fire(SessionEvent.RECORD_RESULT, new Result(UUID.randomUUID(), s.getId(), playerId,
                new BigDecimal("3.75"), List.of(new BigDecimal("3.75"))));
        s.fire(SessionEvent.REJECT_MEASUREMENT);
        s.fire(SessionEvent.RECORD_RESULT, new Result(UUID.randomUUID(), s.getId(), playerId,
                new BigDecimal("3.75"), List.of(new BigDecimal("3.75"))));

        long bestCount = s.getResults().stream().filter(Result::isBest).count();
        assertEquals(1, bestCount);
    }

    @Test
    @DisplayName("Інваріант БП4 (Z TestingRegistry): у COMPLETED усі результати мають SyncStatus.SYNCED")
    void completedSessionMeansAllResultsSynced() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        TrainingSession s = new TrainingSession(UUID.randomUUID(), teamId, "Sprint 30m", new SyncManager(new LocalStore(), true));
        s.fire(SessionEvent.SCHEDULE);
        s.fire(SessionEvent.START);
        s.fire(SessionEvent.ON_SENSOR_READY);
        s.fire(SessionEvent.RECORD_RESULT, new Result(UUID.randomUUID(), s.getId(), playerId,
                new BigDecimal("3.91"), List.of(new BigDecimal("1.90"), new BigDecimal("3.91"))));
        s.fire(SessionEvent.CONFIRM_RESULTS);
        s.fire(SessionEvent.CONFIRM_SYNC);

        assertEquals(SessionStatus.COMPLETED, s.getStatus());
        assertTrue(s.getResults().stream().allMatch(r -> r.getSyncStatus() == SyncStatus.SYNCED));
    }

    @Test
    @DisplayName("Доменні сутності Coach, Team, Player, Athlete, BluetoothSensor узгоджені з Лаб. 2")
    void domainEntitiesBehavior() {
        Coach coach = new Coach(UUID.randomUUID(), "coach@polissya.ztu.edu.ua", "Олександр Коваленко", "C-01");
        Team team = coach.createTeam("ФК Полісся U-19");
        Player player = new Player(UUID.randomUUID(), null, "Максим Бондар", 17, "POL-017");
        team.addPlayer(player);

        assertEquals(team.getId(), player.getTeamId());
        assertEquals(1, coach.getTeamsCreated());
        assertTrue(coach.exportAnalytics(team).contains(team.getId().toString()));

        Athlete athlete = new Athlete(UUID.randomUUID(), "athlete@ztu.edu.ua", "Максим Бондар", "A-17", LocalDate.of(2007, 5, 10));
        assertNotNull(athlete.authenticate("athlete@ztu.edu.ua"));

        BluetoothSensor sensor = new BluetoothSensor("STM32BLE-01", "Tempo Gate");
        assertTrue(sensor.connect());
        assertEquals(SensorStatus.READY, sensor.getConnectionStatus());
        assertTrue(sensor.readMeasurement().compareTo(BigDecimal.ZERO) > 0);
        sensor.disconnect();
        assertEquals(SensorStatus.DISCONNECTED, sensor.getConnectionStatus());
    }
}
