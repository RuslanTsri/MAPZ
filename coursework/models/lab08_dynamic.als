module tempo_dynamic

abstract sig SessionStatus {}
one sig Draft, Scheduled, Preparing, Measuring, Checking,
        Syncing, PendingSync, Paused, Completed, Cancelled extends SessionStatus {}

sig Result {}

one sig TrainingSession {
  var status: one SessionStatus,
  var attempts: one Int,
  var syncedCount: one Int,
  var queue: set Result
}

fact InitTestingRegistry {
  TrainingSession.status = Draft
  TrainingSession.attempts = 0
  TrainingSession.syncedCount = 0
  no TrainingSession.queue
}

-- Safety invariant (4 conditions aligned with Z TestingRegistry)
fact Invariant {
  always (
    TrainingSession.attempts >= 0 and TrainingSession.attempts <= 3 and
    TrainingSession.syncedCount >= 0 and
    (TrainingSession.status = Completed => no TrainingSession.queue) and
    (TrainingSession.status = Cancelled => no TrainingSession.queue)
  )
}

pred stutter {
  TrainingSession.status' = TrainingSession.status
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T2: schedule (Draft -> Scheduled)
pred schedule {
  TrainingSession.status = Draft
  TrainingSession.status' = Scheduled
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T4: start (Scheduled -> Preparing)
pred startSession {
  TrainingSession.status = Scheduled
  TrainingSession.status' = Preparing
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T6: onSensorReady (Preparing -> Measuring)
pred onSensorReady {
  TrainingSession.status = Preparing
  TrainingSession.status' = Measuring
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T7: recordResult (Measuring -> Checking)
pred recordResult {
  TrainingSession.status = Measuring
  TrainingSession.attempts < 3
  some r: Result | r not in TrainingSession.queue and TrainingSession.queue' = TrainingSession.queue + r
  TrainingSession.attempts' = plus[TrainingSession.attempts, 1]
  TrainingSession.status' = Checking
  TrainingSession.syncedCount' = TrainingSession.syncedCount
}

-- T8: rejectMeasurement (Checking -> Measuring, attempts < 3)
pred rejectMeasurement {
  TrainingSession.status = Checking
  TrainingSession.attempts < 3
  TrainingSession.status' = Measuring
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T9: confirmResults (Checking -> Syncing)
pred confirmResults {
  TrainingSession.status = Checking
  some TrainingSession.queue
  TrainingSession.status' = Syncing
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T10: cancelWithoutResults (Checking -> Cancelled, attempts >= 3)
pred cancelWithoutResults {
  TrainingSession.status = Checking
  TrainingSession.attempts >= 3
  TrainingSession.status' = Cancelled
  no TrainingSession.queue'
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
}

-- T11: onSyncTimeout (Syncing -> PendingSync)
pred onSyncTimeout {
  TrainingSession.status = Syncing
  TrainingSession.status' = PendingSync
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T12: onConnectionRestored (PendingSync -> Syncing)
pred onConnectionRestored {
  TrainingSession.status = PendingSync
  TrainingSession.status' = Syncing
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T13: pause (Measuring -> Paused)
pred pauseSession {
  TrainingSession.status = Measuring
  TrainingSession.status' = Paused
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T14: resume (Paused -> Measuring)
pred resumeSession {
  TrainingSession.status = Paused
  TrainingSession.status' = Measuring
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- T15: confirmSync (Syncing -> Completed)
pred confirmSync {
  TrainingSession.status = Syncing
  TrainingSession.status' = Completed
  TrainingSession.syncedCount' = plus[TrainingSession.syncedCount, #TrainingSession.queue]
  no TrainingSession.queue'
  TrainingSession.attempts' = TrainingSession.attempts
}

fact Traces {
  always (
    schedule or startSession or onSensorReady or recordResult or
    rejectMeasurement or confirmResults or cancelWithoutResults or
    onSyncTimeout or onConnectionRestored or pauseSession or
    resumeSession or confirmSync or stutter
  )
}

-- Fairness assumptions: coach and SyncManager eventually progress active steps
fact Fairness {
  always (TrainingSession.status = Draft => eventually schedule)
  always (TrainingSession.status = Scheduled => eventually startSession)
  always (TrainingSession.status = Preparing => eventually onSensorReady)
  always (TrainingSession.status = Measuring => eventually (recordResult or pauseSession))
  always (TrainingSession.status = Paused => eventually resumeSession)
  always (TrainingSession.status = Checking => eventually (confirmResults or cancelWithoutResults))
  always (TrainingSession.status = PendingSync => eventually onConnectionRestored)
  always (TrainingSession.status = Syncing => eventually confirmSync)
}

assert AttemptsAtMostThree {
  always TrainingSession.attempts <= 3
}
check AttemptsAtMostThree for 3 but 7 Int, 10 steps expect 0

assert CompletedEventuallyReached {
  eventually (TrainingSession.status = Completed or TrainingSession.status = Cancelled)
}
check CompletedEventuallyReached for 3 but 7 Int, 10 steps expect 0

pred FullHappyPath {
  schedule; startSession; onSensorReady; recordResult; confirmResults; confirmSync
}
run FullHappyPath for 3 but 7 Int, 8 steps expect 1

-- Reachability runs for all 10 states of TrainingSession
pred ReachDraft {
  eventually TrainingSession.status = Draft
}
run ReachDraft for 3 but 7 Int, 10 steps expect 1

pred ReachScheduled {
  eventually TrainingSession.status = Scheduled
}
run ReachScheduled for 3 but 7 Int, 10 steps expect 1

pred ReachPreparing {
  eventually TrainingSession.status = Preparing
}
run ReachPreparing for 3 but 7 Int, 10 steps expect 1

pred ReachMeasuring {
  eventually TrainingSession.status = Measuring
}
run ReachMeasuring for 3 but 7 Int, 10 steps expect 1

pred ReachChecking {
  eventually TrainingSession.status = Checking
}
run ReachChecking for 3 but 7 Int, 10 steps expect 1

pred ReachSyncing {
  eventually TrainingSession.status = Syncing
}
run ReachSyncing for 3 but 7 Int, 10 steps expect 1

pred ReachPendingSync {
  eventually TrainingSession.status = PendingSync
}
run ReachPendingSync for 3 but 7 Int, 10 steps expect 1

pred ReachPaused {
  eventually TrainingSession.status = Paused
}
run ReachPaused for 3 but 7 Int, 10 steps expect 1

pred ReachCompleted {
  eventually TrainingSession.status = Completed
}
run ReachCompleted for 3 but 7 Int, 10 steps expect 1

pred ReachCancelled {
  eventually TrainingSession.status = Cancelled
}
run ReachCancelled for 3 but 7 Int, 10 steps expect 1
