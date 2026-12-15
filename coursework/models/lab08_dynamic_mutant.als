module tempo_dynamic_mutant

-- Mutation experiment: remove the guard `TrainingSession.attempts < 3`
-- in `recordResult` (and relax the Invariant upper bound) to verify that
-- `AttemptsAtMostThree` catches the injected defect with a counterexample.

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

-- Relaxed invariant (mutant: upper bound attempts <= 3 removed)
fact MutantInvariant {
  always (
    TrainingSession.attempts >= 0 and
    TrainingSession.syncedCount >= 0
  )
}

pred stutter {
  TrainingSession.status' = TrainingSession.status
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

pred schedule {
  TrainingSession.status = Draft
  TrainingSession.status' = Scheduled
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

pred startSession {
  TrainingSession.status = Scheduled
  TrainingSession.status' = Preparing
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

pred onSensorReady {
  TrainingSession.status = Preparing
  TrainingSession.status' = Measuring
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

-- MUTANT: guard `TrainingSession.attempts < 3` intentionally removed!
pred recordResult_Mutant {
  TrainingSession.status = Measuring
  some r: Result | TrainingSession.queue' = TrainingSession.queue + r
  TrainingSession.attempts' = plus[TrainingSession.attempts, 1]
  TrainingSession.status' = Checking
  TrainingSession.syncedCount' = TrainingSession.syncedCount
}

pred rejectMeasurement_Mutant {
  TrainingSession.status = Checking
  TrainingSession.status' = Measuring
  TrainingSession.attempts' = TrainingSession.attempts
  TrainingSession.syncedCount' = TrainingSession.syncedCount
  TrainingSession.queue' = TrainingSession.queue
}

fact MutantTraces {
  always (
    schedule or startSession or onSensorReady or
    recordResult_Mutant or rejectMeasurement_Mutant or stutter
  )
}

assert AttemptsAtMostThree {
  always TrainingSession.attempts <= 3
}
-- Expected: 1 (SAT - counterexample found: attempts reaches 4)
check AttemptsAtMostThree for 3 but 7 Int, 12 steps expect 1
