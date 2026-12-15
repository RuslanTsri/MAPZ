package ua.ztu.mapz.tempometrics.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class TrainingSessionStateMachineTest {

    private final UUID teamId = UUID.randomUUID();
    private final UUID playerId = UUID.randomUUID();

    private TrainingSession newDraft() {
        return new TrainingSession(UUID.randomUUID(), teamId, "Sprint 30m", new SyncManager(new LocalStore(), true));
    }

    private Result validResult(TrainingSession s, String seconds) {
        return new Result(UUID.randomUUID(), s.getId(), playerId,
                new BigDecimal(seconds), List.of(new BigDecimal("1.10"), new BigDecimal("2.15"), new BigDecimal(seconds)));
    }

    private void moveToMeasuring(TrainingSession s) {
        s.fire(SessionEvent.SCHEDULE);
        s.fire(SessionEvent.START);
        s.fire(SessionEvent.ON_SENSOR_READY);
    }

    @Test
    @DisplayName("ТК-01 Повний цикл тестування та синхронізації (T1, T2, T4, T6, T7, T9, T15, T16)")
    void tk01FullHappyPath() {
        TrainingSession s = newDraft();
        assertEquals(SessionStatus.DRAFT, s.getStatus());

        s.fire(SessionEvent.SCHEDULE);
        assertEquals(SessionStatus.SCHEDULED, s.getStatus());

        s.fire(SessionEvent.START);
        assertEquals(SessionStatus.PREPARING, s.getStatus());

        s.fire(SessionEvent.ON_SENSOR_READY);
        assertEquals(SessionStatus.MEASURING, s.getStatus());

        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "3.94"));
        assertEquals(SessionStatus.CHECKING, s.getStatus());

        s.fire(SessionEvent.CONFIRM_RESULTS);
        assertEquals(SessionStatus.SYNCING, s.getStatus());

        s.fire(SessionEvent.CONFIRM_SYNC);
        assertEquals(SessionStatus.COMPLETED, s.getStatus());

        s.fire(SessionEvent.ARCHIVE);
        assertEquals(SessionStatus.ARCHIVED, s.getStatus());

        assertEquals(1, s.getMeasuringEntryCount());
        assertEquals(1, s.getMeasuringExitCount());
    }

    @Test
    @DisplayName("ТК-02 Офлайн-черга SyncManager при таймауті API (T11, T12, T15)")
    void tk02OfflineQueueAndRestore() {
        TrainingSession s = newDraft();
        moveToMeasuring(s);
        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.05"));
        s.fire(SessionEvent.CONFIRM_RESULTS);
        assertEquals(SessionStatus.SYNCING, s.getStatus());

        s.fire(SessionEvent.ON_SYNC_TIMEOUT);
        assertEquals(SessionStatus.PENDING_SYNC, s.getStatus());
        assertEquals(1, s.getSyncManager().getQueueSize());

        s.fire(SessionEvent.ON_CONNECTION_RESTORED);
        assertEquals(SessionStatus.SYNCING, s.getStatus());
        assertEquals(0, s.getSyncManager().getQueueSize());

        s.fire(SessionEvent.CONFIRM_SYNC);
        assertEquals(SessionStatus.COMPLETED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-03 Призупинення та відновлення через глибоку історію H* (T13, T14)")
    void tk03PauseAndResumeDeepHistory() {
        TrainingSession s = newDraft();
        moveToMeasuring(s);
        assertEquals(1, s.getMeasuringEntryCount());

        s.fire(SessionEvent.PAUSE);
        assertEquals(SessionStatus.PAUSED, s.getStatus());
        assertEquals(1, s.getMeasuringExitCount());

        s.fire(SessionEvent.RESUME);
        assertEquals(SessionStatus.MEASURING, s.getStatus());
        assertEquals(2, s.getMeasuringEntryCount());
    }

    @Test
    @DisplayName("ТК-04 Скасування запланованої сесії (T2, T5)")
    void tk04CancelScheduled() {
        TrainingSession s = newDraft();
        s.fire(SessionEvent.SCHEDULE);
        s.fire(SessionEvent.CANCEL);
        assertEquals(SessionStatus.CANCELLED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-05 Повторний забіг після відхилення виміру (T7, T8, T9)")
    void tk05RetryAfterRejection() {
        TrainingSession s = newDraft();
        moveToMeasuring(s);

        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.50"));
        assertEquals(1, s.getAttempts());
        s.fire(SessionEvent.REJECT_MEASUREMENT);
        assertEquals(SessionStatus.MEASURING, s.getStatus());

        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "3.89"));
        assertEquals(2, s.getAttempts());
        s.fire(SessionEvent.CONFIRM_RESULTS);
        assertEquals(SessionStatus.SYNCING, s.getStatus());
    }

    @Test
    @DisplayName("ТК-06 Граничне значення: attempts = 2 < 3 (T8 дозволено)")
    void tk06BoundaryAttemptsBelowThree() {
        TrainingSession s = newDraft();
        moveToMeasuring(s);

        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.40"));
        s.fire(SessionEvent.REJECT_MEASUREMENT);
        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.30"));
        assertEquals(2, s.getAttempts());

        s.fire(SessionEvent.REJECT_MEASUREMENT);
        assertEquals(SessionStatus.MEASURING, s.getStatus());
    }

    @Test
    @DisplayName("ТК-07 Граничне значення: attempts = 3 >= 3 (T8 відхилено, T10 -> CANCELLED)")
    void tk07BoundaryAttemptsAtThree() {
        TrainingSession s = newDraft();
        moveToMeasuring(s);

        for (int i = 0; i < 2; i++) {
            s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.40"));
            s.fire(SessionEvent.REJECT_MEASUREMENT);
        }
        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.40"));
        assertEquals(3, s.getAttempts());

        assertThrows(TransitionRejectedException.class, () -> s.fire(SessionEvent.REJECT_MEASUREMENT));
        s.fire(SessionEvent.CANCEL_WITHOUT_RESULTS);
        assertEquals(SessionStatus.CANCELLED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-08 Хибна охоронна умова старту без визначеної команди (T4 відхилено)")
    void tk08StartRejectedWithoutTeam() {
        TrainingSession s = new TrainingSession(UUID.randomUUID(), null, "Sprint 30m", new SyncManager(new LocalStore(), true));
        s.fire(SessionEvent.SCHEDULE);
        assertThrows(TransitionRejectedException.class, () -> s.fire(SessionEvent.START));
        assertEquals(SessionStatus.SCHEDULED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-09 Внутрішній перехід I1 оновлення стану BluetoothSensor без entry/exit")
    void tk09InternalTransitionUpdateSensorStatus() {
        TrainingSession s = newDraft();
        moveToMeasuring(s);
        int entriesBefore = s.getMeasuringEntryCount();
        int exitsBefore = s.getMeasuringExitCount();

        s.fire(SessionEvent.UPDATE_SENSOR_STATUS, SensorStatus.TIMEOUT);

        assertEquals(SessionStatus.MEASURING, s.getStatus());
        assertEquals(SensorStatus.TIMEOUT, s.getSensorStatus());
        assertEquals(entriesBefore, s.getMeasuringEntryCount());
        assertEquals(exitsBefore, s.getMeasuringExitCount());
    }

    @Test
    @DisplayName("ТК-13 Скасування чернетки (T3)")
    void tk13CancelDraft() {
        TrainingSession s = newDraft();
        s.fire(SessionEvent.CANCEL);
        assertEquals(SessionStatus.CANCELLED, s.getStatus());
    }

    @ParameterizedTest(name = "{0}: у стані {1} подія {2} відхиляється")
    @MethodSource("hiddenPathCases")
    @DisplayName("ТК-10..ТК-12, ТК-14 Негативні тести прихованих шляхів")
    void hiddenPathsAreRejected(String tkId, SessionStatus targetState, SessionEvent forbiddenEvent) {
        TrainingSession s = advanceToState(targetState);
        assertThrows(TransitionRejectedException.class, () -> s.fire(forbiddenEvent));
        assertEquals(targetState, s.getStatus());
    }

    private static Stream<Arguments> hiddenPathCases() {
        return Stream.of(
                Arguments.of("ТК-10", SessionStatus.PREPARING, SessionEvent.RECORD_RESULT),
                Arguments.of("ТК-11", SessionStatus.COMPLETED, SessionEvent.PAUSE),
                Arguments.of("ТК-12", SessionStatus.PENDING_SYNC, SessionEvent.CONFIRM_SYNC),
                Arguments.of("ТК-14", SessionStatus.SYNCING, SessionEvent.CONFIRM_RESULTS),
                Arguments.of("Прихований-5", SessionStatus.DRAFT, SessionEvent.CONFIRM_SYNC),
                Arguments.of("Прихований-6", SessionStatus.CANCELLED, SessionEvent.START)
        );
    }

    private TrainingSession advanceToState(SessionStatus target) {
        TrainingSession s = newDraft();
        if (target == SessionStatus.DRAFT) return s;
        s.fire(SessionEvent.SCHEDULE);
        if (target == SessionStatus.SCHEDULED) return s;
        s.fire(SessionEvent.START);
        if (target == SessionStatus.PREPARING) return s;
        s.fire(SessionEvent.ON_SENSOR_READY);
        if (target == SessionStatus.MEASURING) return s;
        if (target == SessionStatus.PAUSED) {
            s.fire(SessionEvent.PAUSE);
            return s;
        }
        s.fire(SessionEvent.RECORD_RESULT, validResult(s, "3.99"));
        if (target == SessionStatus.CHECKING) return s;
        s.fire(SessionEvent.CONFIRM_RESULTS);
        if (target == SessionStatus.SYNCING) return s;
        if (target == SessionStatus.PENDING_SYNC) {
            s.fire(SessionEvent.ON_SYNC_TIMEOUT);
            return s;
        }
        if (target == SessionStatus.COMPLETED) {
            s.fire(SessionEvent.CONFIRM_SYNC);
            return s;
        }
        if (target == SessionStatus.CANCELLED) {
            s.fire(SessionEvent.REJECT_MEASUREMENT);
            s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.10"));
            s.fire(SessionEvent.REJECT_MEASUREMENT);
            s.fire(SessionEvent.RECORD_RESULT, validResult(s, "4.20"));
            s.fire(SessionEvent.CANCEL_WITHOUT_RESULTS);
            return s;
        }
        return s;
    }
}
