package ua.ztu.mapz.tempometrics.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Перевірка інваріантів Z, VDM-SL та Alloy 6 у доменній моделі")
class TempoMetricsInvariantsTest {

    @Test
    @DisplayName("Інваріант БП2: fullTime > 0 та кількість гейтів <= 8")
    void invariantFullTimePositiveAndMaxGates() {
        UUID sid = UUID.randomUUID();
        UUID pid = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () ->
                new Result(UUID.randomUUID(), sid, pid, BigDecimal.ZERO, List.of(new BigDecimal("1.0"))));
        assertThrows(IllegalArgumentException.class, () ->
                new Result(UUID.randomUUID(), sid, pid, new BigDecimal("-0.5"), List.of(new BigDecimal("1.0"))));

        List<BigDecimal> nineGates = Arrays.asList(
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE);
        assertThrows(IllegalArgumentException.class, () ->
                new Result(UUID.randomUUID(), sid, pid, new BigDecimal("5.0"), nineGates));
    }

    @Test
    @DisplayName("Інваріант БП5 (контрприклад Alloy): лише один isBest=true на гравця при рівності часу")
    void invariantUniqueIsBestOnTie() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        TrainingSession session = new TrainingSession(UUID.randomUUID(), teamId, "Sprint 30m", new SyncManager(new LocalStore()));
        session.schedule();
        session.start(LocalDateTime.now());
        session.onSensorReady();

        Result r1 = new Result(UUID.randomUUID(), session.getId(), playerId, new BigDecimal("3.80"), List.of(new BigDecimal("3.80")));
        session.recordResult(r1);
        session.rejectMeasurement();
        // Перевіримо два валідні записи через перерахунок при однаковому часі
        Result r2 = new Result(UUID.randomUUID(), session.getId(), playerId, new BigDecimal("3.80"), List.of(new BigDecimal("3.80")));
        session.recordResult(r2);

        long bestCount = session.getResults().stream().filter(Result::isBest).count();
        assertEquals(1, bestCount);
    }

    @Test
    @DisplayName("Інваріант БП4: у стані Completed усі результати мають SyncStatus.SYNCED")
    void invariantCompletedMeansAllSynced() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        TrainingSession session = new TrainingSession(UUID.randomUUID(), teamId, "Sprint 30m", new SyncManager(new LocalStore()));
        session.schedule();
        session.start(LocalDateTime.now());
        session.onSensorReady();
        session.recordResult(new Result(UUID.randomUUID(), session.getId(), playerId, new BigDecimal("3.91"), List.of(new BigDecimal("3.91"))));
        session.confirmResults();
        session.confirmSync();

        assertEquals(SessionStatus.COMPLETED, session.getStatus());
        assertTrue(session.getResults().stream().allMatch(r -> r.getSyncStatus() == SyncStatus.SYNCED));
    }

    @Test
    @DisplayName("Доменні класи Coach, Team, Player та BluetoothSensor узгоджені з Лаб. 2")
    void domainClassesCollaboration() {
        Coach coach = new Coach(UUID.randomUUID(), "coach@polissya.ztu.edu.ua", "Олександр Коваленко", "C-01");
        Team team = coach.createTeam("ФК Полісся U-19");
        Player player = new Player(UUID.randomUUID(), null, "Максим Бондар", 17, "POL-017");
        team.addPlayer(player);

        BluetoothSensor sensor = new BluetoothSensor("STM32BLE-01", "TempoGate");
        assertTrue(sensor.connect());
        assertEquals(SensorStatus.READY, sensor.getConnectionStatus());
        assertEquals(team.getId(), player.getTeamId());
        assertEquals(1, coach.getTeamsCreated());
    }
}
