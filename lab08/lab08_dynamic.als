-- Lab08 variant 8: dynamic Alloy 6 model for Tempo Metrics session lifecycle.
-- Fragment from Lab05 state machine + Lab07 Z spec.
-- Names use apostrophe U+02BC, not ASCII apostrophe.

module lab08_dynamic

abstract sig SessionState {}
one sig Draft, Ready, Measuring, WaitingSync, Synced, Completed, Cancelled, Paused extends SessionState {}

sig Result {}

one sig Session {
  var state: one SessionState,
  var attempts: one Int,
  var syncedCount: one Int,
  var queue: set Result
}

pred Init {
  Session.state = Draft
  Session.attempts = 0
  Session.syncedCount = 0
  no Session.queue
}

pred Invariant {
  Session.attempts >= 0 and Session.attempts <= 3 and
  Session.syncedCount >= 0 and
  (Session.state = Completed => no Session.queue)
}

pred Stutter {
  Session.state' = Session.state
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T1
pred Prepare {
  Session.state = Draft
  Session.state' = Ready
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T2
-- Mutation experiment: comment the next line (`Session.attempts < 3`) and run
-- `check AttemptsWithinLimit` to obtain a counterexample trace.
pred CaptureResult {
  Session.state = Ready
  Session.attempts < 3
  some r: Result | r not in Session.queue and Session.queue' = Session.queue + r
  Session.attempts' = plus[Session.attempts, 1]
  Session.state' = Measuring
  Session.syncedCount' = Session.syncedCount
}

-- T3
pred ConfirmResult {
  Session.state = Measuring
  some Session.queue
  Session.state' = WaitingSync
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- Retry after invalid measurement (returns to Ready, attempt already counted).
pred RetryMeasurement {
  Session.state = Measuring
  Session.state' = Ready
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T4
pred Pause {
  Session.state = Ready
  Session.state' = Paused
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T5
pred Resume {
  Session.state = Paused
  Session.state' = Ready
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T6
pred CancelReady {
  Session.state = Ready
  Session.state' = Cancelled
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T7
pred CancelPaused {
  Session.state = Paused
  Session.state' = Cancelled
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

-- T8
pred Sync {
  Session.state = WaitingSync
  some Session.queue
  Session.state' = Synced
  Session.attempts' = Session.attempts
  Session.syncedCount' = plus[Session.syncedCount, #Session.queue]
  no Session.queue'
}

-- T9
pred Complete {
  Session.state = Synced
  Session.state' = Completed
  Session.attempts' = Session.attempts
  Session.syncedCount' = Session.syncedCount
  Session.queue' = Session.queue
}

fact Trace {
  Init
  always (
    Prepare or CaptureResult or ConfirmResult or RetryMeasurement or
    Pause or Resume or CancelReady or CancelPaused or
    Sync or Complete or Stutter
  )
}

pred Fairness {
  (eventually always Session.state = Draft implies always eventually Prepare)
  (eventually always Session.state = Ready and Session.attempts < 3 implies always eventually CaptureResult)
  (eventually always Session.state = Ready and Session.attempts >= 3 implies always eventually (CancelReady or Pause))
  (eventually always Session.state = Measuring implies always eventually (ConfirmResult or RetryMeasurement))
  (eventually always Session.state = WaitingSync and some Session.queue implies always eventually Sync)
  (eventually always Session.state = Synced implies always eventually Complete)
  (eventually always Session.state = Paused implies always eventually (Resume or CancelPaused))
}

assert AttemptsWithinLimit {
  always Invariant
}
check AttemptsWithinLimit for 4 but 7 Int, 10 steps

-- Liveness without fairness assumptions: expected counterexample (stutter/loop possible).
assert TerminalWithoutFairness {
  eventually (Session.state = Completed or Session.state = Cancelled)
}
check TerminalWithoutFairness for 4 but 7 Int, 10 steps

assert TerminalReachableUnderFairness {
  Fairness implies eventually (Session.state = Completed or Session.state = Cancelled)
}
check TerminalReachableUnderFairness for 4 but 7 Int, 10 steps

pred ReachPaused {
  eventually Session.state = Paused
}
run ReachPaused for 4 but 7 Int, 8 steps

pred ReachCancelled {
  eventually Session.state = Cancelled
}
run ReachCancelled for 4 but 7 Int, 8 steps

pred ReachCompleted {
  eventually Session.state = Completed
}
run ReachCompleted for 4 but 7 Int, 10 steps

pred ReachDraft { Session.state = Draft }
run ReachDraft for 4 but 7 Int, 1 steps
pred ReachReady { eventually Session.state = Ready }
run ReachReady for 4 but 7 Int, 4 steps
pred ReachMeasuring { eventually Session.state = Measuring }
run ReachMeasuring for 4 but 7 Int, 6 steps
pred ReachWaitingSync { eventually Session.state = WaitingSync }
run ReachWaitingSync for 4 but 7 Int, 8 steps
pred ReachSynced { eventually Session.state = Synced }
run ReachSynced for 4 but 7 Int, 10 steps

pred FullScenario {
  Prepare; CaptureResult; ConfirmResult; Sync; Complete
}
run FullScenario for 4 but 8 Int, 10 steps

pred PauseScenario {
  Prepare; Pause; Resume; CaptureResult; ConfirmResult; Sync; Complete
}
run PauseScenario for 4 but 8 Int, 12 steps
