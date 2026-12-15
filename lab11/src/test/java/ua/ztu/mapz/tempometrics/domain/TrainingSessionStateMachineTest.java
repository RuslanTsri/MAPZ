package ua.ztu.mapz.tempometrics.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Машина станів TrainingSession: тест-кейси ТК-01..ТК-14 (Лаб. 10)")
class TrainingSessionStateMachineTest {

    private static final UUID TEAM_ID = UUID.randomUUID();
    private static final UUID PLAYER_ID = UUID.randomUUID();

    private TrainingSession newDraftSession() {
        return new TrainingSession(UUID.randomUUID(), TEAM_ID, "Sprint 30m", new SyncManager(new LocalStore()));
    }

    private Result validResult(TrainingSession session, String time) {
        return new Result(UUID.randomUUID(), session.getId(), PLAYER_ID,
                new BigDecimal(time), Arrays.asList(new BigDecimal("1.10"), new BigDecimal(time)));
    }

    private TrainingSession advanceToMeasuring(TrainingSession s) {
        s.schedule();
        s.start(LocalDateTime.now());
        s.onSensorReady();
        return s;
    }

    @Test
    @DisplayName("ТК-01 Повний цикл тестування та синхронізації (T1, T2, T4, T6, T7, T9, T15, T16)")
    void tk01FullHappyPath() {
        TrainingSession s = newDraftSession();
        assertEquals(SessionStatus.DRAFT, s.getStatus());

        s.schedule();
        assertEquals(SessionStatus.SCHEDULED, s.getStatus());

        s.start(LocalDateTime.now());
        assertEquals(SessionStatus.PREPARING, s.getStatus());

        s.onSensorReady();
        assertEquals(SessionStatus.MEASURING, s.getStatus());

        s.recordResult(validResult(s, "3.94"));
        assertEquals(SessionStatus.CHECKING, s.getStatus());

        s.confirmResults();
        assertEquals(SessionStatus.SYNCING, s.getStatus());

        s.confirmSync();
        assertEquals(SessionStatus.COMPLETED, s.getStatus());

        s.archive();
        assertEquals(SessionStatus.ARCHIVED, s.getStatus());
        assertEquals(1, s.getMeasuringEntryCount());
        assertEquals(1, s.getMeasuringExitCount());
    }

    @Test
    @DisplayName("ТК-02 Офлайн-черга SyncManager при таймауті API (T11, T12, T15)")
    void tk02OfflineSyncQueueAndRestore() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "4.05"));
        s.confirmResults();

        s.onSyncTimeout();
        assertEquals(SessionStatus.PENDING_SYNC, s.getStatus());
        assertEquals(1, s.getSyncManager().getQueueSize());
        assertFalse(s.getSyncManager().isOnline());

        s.onConnectionRestored();
        assertEquals(SessionStatus.SYNCING, s.getStatus());
        assertEquals(0, s.getSyncManager().getQueueSize());

        s.confirmSync();
        assertEquals(SessionStatus.COMPLETED, s.getStatus());
        assertEquals(SyncStatus.SYNCED, s.getResults().get(0).getSyncStatus());
    }

    @Test
    @DisplayName("ТК-03 Призупинення та відновлення через глибоку історію H* (T13, T14)")
    void tk03PauseAndResumeViaDeepHistory() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        assertEquals(1, s.getMeasuringEntryCount());

        s.pause();
        assertEquals(SessionStatus.PAUSED, s.getStatus());
        assertEquals(1, s.getMeasuringExitCount());

        s.resume();
        assertEquals(SessionStatus.MEASURING, s.getStatus());
        assertEquals(2, s.getMeasuringEntryCount());
    }

    @Test
    @DisplayName("ТК-04 Скасування запланованої сесії (T2, T5)")
    void tk04CancelScheduledSession() {
        TrainingSession s = newDraftSession();
        s.schedule();
        s.cancel();
        assertEquals(SessionStatus.CANCELLED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-05 Повторний забіг після відхилення виміру (T7, T8, T7, T9)")
    void tk05RetryAfterRejectedMeasurement() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "4.50"));
        s.rejectMeasurement();
        assertEquals(SessionStatus.MEASURING, s.getStatus());
        assertEquals(1, s.getAttempts());

        s.recordResult(validResult(s, "3.92"));
        s.confirmResults();
        assertEquals(SessionStatus.SYNCING, s.getStatus());
        assertEquals(1, s.getResults().size());
    }

    @Test
    @DisplayName("ТК-06 Граничне значення: спроби 2 < 3 (T8 дозволено)")
    void tk06BoundaryAttemptsTwoAllowsReject() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "4.40"));
        s.rejectMeasurement();
        s.recordResult(validResult(s, "4.30"));
        assertEquals(2, s.getAttempts());

        s.rejectMeasurement();
        assertEquals(SessionStatus.MEASURING, s.getStatus());
    }

    @Test
    @DisplayName("ТК-07 Граничне значення: спроби = 3 (T8 відхилено, T10 -> Cancelled)")
    void tk07BoundaryAttemptsThreeTriggersCancel() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "4.40"));
        s.rejectMeasurement();
        s.recordResult(validResult(s, "4.30"));
        s.rejectMeasurement();
        s.recordResult(validResult(s, "4.20"));
        assertEquals(3, s.getAttempts());

        assertThrows(TransitionRejectedException.class, s::rejectMeasurement);
        s.cancelWithoutResults();
        assertEquals(SessionStatus.CANCELLED, s.getStatus());
        assertTrue(s.getResults().isEmpty());
    }

    @Test
    @DisplayName("ТК-08 Граничне значення: старт без визначеної команди відхилено (T4)")
    void tk08StartWithoutTeamRejected() {
        TrainingSession s = new TrainingSession(UUID.randomUUID(), null, "Sprint 30m", new SyncManager(new LocalStore()));
        s.schedule();
        assertThrows(TransitionRejectedException.class, () -> s.start(LocalDateTime.now()));
        assertEquals(SessionStatus.SCHEDULED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-09 Внутрішній перехід I1 updateSensorStatus без виклику entry/exit")
    void tk09InternalTransitionDoesNotTriggerEntryExit() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        int entriesBefore = s.getMeasuringEntryCount();
        int exitsBefore = s.getMeasuringExitCount();

        s.updateSensorStatus(SensorStatus.READY);
        assertEquals(SessionStatus.MEASURING, s.getStatus());
        assertEquals(entriesBefore, s.getMeasuringEntryCount());
        assertEquals(exitsBefore, s.getMeasuringExitCount());
    }

    @Test
    @DisplayName("ТК-10 Негативний тест: спроба зафіксувати результат у Preparing")
    void tk10RecordResultInPreparingRejected() {
        TrainingSession s = newDraftSession();
        s.schedule();
        s.start(LocalDateTime.now());
        assertEquals(SessionStatus.PREPARING, s.getStatus());

        assertThrows(TransitionRejectedException.class, () -> s.recordResult(validResult(s, "3.90")));
        assertEquals(SessionStatus.PREPARING, s.getStatus());
    }

    @Test
    @DisplayName("ТК-11 Негативний тест: спроба призупинити завершену сесію Completed")
    void tk11PauseCompletedSessionRejected() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "3.90"));
        s.confirmResults();
        s.confirmSync();
        assertEquals(SessionStatus.COMPLETED, s.getStatus());

        assertThrows(TransitionRejectedException.class, s::pause);
        assertEquals(SessionStatus.COMPLETED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-12 Негативний тест: confirmSync зі стану PendingSync відхилено")
    void tk12ConfirmSyncFromPendingSyncRejected() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "3.90"));
        s.confirmResults();
        s.onSyncTimeout();
        assertEquals(SessionStatus.PENDING_SYNC, s.getStatus());

        assertThrows(TransitionRejectedException.class, s::confirmSync);
        assertEquals(SessionStatus.PENDING_SYNC, s.getStatus());
    }

    @Test
    @DisplayName("ТК-13 Скасування чернетки (T3)")
    void tk13CancelDraft() {
        TrainingSession s = newDraftSession();
        s.cancel();
        assertEquals(SessionStatus.CANCELLED, s.getStatus());
    }

    @Test
    @DisplayName("ТК-14 Негативний тест: повторне confirmResults у Syncing відхилено")
    void tk14ConfirmResultsInSyncingRejected() {
        TrainingSession s = advanceToMeasuring(newDraftSession());
        s.recordResult(validResult(s, "3.90"));
        s.confirmResults();
        assertEquals(SessionStatus.SYNCING, s.getStatus());

        assertThrows(TransitionRejectedException.class, s::confirmResults);
        assertEquals(SessionStatus.SYNCING, s.getStatus());
    }

    @ParameterizedTest(name = "Прихований шлях: {0} у стані {1} відхилено")
    @DisplayName("Параметризований тест прихованих шляхів таблиці «стан × подія»")
    @CsvSource({
            "RECORD_RESULT, DRAFT",
            "CONFIRM_SYNC, DRAFT",
            "PAUSE, SCHEDULED",
            "CONFIRM_RESULTS, MEASURING",
            "RESUME, SYNCING",
            "START, COMPLETED"
    })
    void hiddenPathsRejected(SessionEvent event, SessionStatus targetState) {
        TrainingSession s = newDraftSession();
        if (targetState == SessionStatus.SCHEDULED) {
            s.schedule();
        } else if (targetState == SessionStatus.MEASURING) {
            advanceToMeasuring(s);
        } else if (targetState == SessionStatus.SYNCING) {
            advanceToMeasuring(s);
            s.recordResult(validResult(s, "3.95"));
            s.confirmResults();
        } else if (targetState == SessionStatus.COMPLETED) {
            advanceToMeasuring(s);
            s.recordResult(validResult(s, "3.95"));
            s.confirmResults();
            s.confirmSync();
        }
        assertEquals(targetState, s.getStatus());
        assertThrows(TransitionRejectedException.class, () -> s.fire(event, null));
        assertEquals(targetState, s.getStatus());
    }
}
