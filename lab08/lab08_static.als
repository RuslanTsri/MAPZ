-- Lab08 variant 8: static Alloy model for Tempo Metrics.
-- Domain fragment (Lab02): team, athlete, session, result, sensor, OTA, sync queue.
-- Names use apostrophe U+02BC, not ASCII apostrophe.

module lab08_static

abstract sig User {}
sig Coach extends User {}
sig Athlete extends User {}

abstract sig Service {}
one sig BluetoothSensor extends Service {}
one sig ExpoOta extends Service {}

abstract sig SessionStatus {}
one sig Draft, Scheduled, Running, WaitingSync, Synced, Completed, Cancelled extends SessionStatus {}

sig Team {
  coach: one Coach,
  athletes: set Athlete
}

sig Session {
  team: one Team,
  status: one SessionStatus,
  results: set Result
}

sig Result {
  athlete: one Athlete,
  sensor: one BluetoothSensor,
  ms: one Int,
  gate: one Int
}

sig SyncQueue {
  item: one Result
}

-- Structural domain facts (not the business invariant under test).
fact AthleteBelongsToOneTeam {
  all a: Athlete | lone athletes.a
}
fact ResultBelongsToOneSession {
  all r: Result | one results.r
}
fact QueueContainsSessionResult {
  all q: SyncQueue | q.item in Session.results
}
fact QueueOnlyUnsynced {
  all q: SyncQueue | q.item.(~results).status in WaitingSync + Completed
}

-- Finite-domain bounds.
fact TimeAndGateBounds {
  all r: Result | r.ms > 0 and r.gate >= 0 and r.gate <= 8
}

pred SampleInstance {
  some s: Session |
    #s.results = 2 and
    #s.team.athletes >= 2 and
    s.status = WaitingSync
}
run SampleInstance for 5 but 7 Int

pred QueueNotEmpty {
  some SyncQueue
}
run QueueNotEmpty for 5 but 7 Int

pred ReachableRunningSession {
  some s: Session | s.status = Running
}
run ReachableRunningSession for 5 but 7 Int

assert ResultHasSingleSession {
  all disj s1, s2: Session | no s1.results & s2.results
}
check ResultHasSingleSession for 5 but 7 Int

assert AthleteInSingleTeam {
  all disj t1, t2: Team | no t1.athletes & t2.athletes
}
check AthleteInSingleTeam for 5 but 7 Int

-- Domain precondition (kept as fact for base model). Mutation experiment:
-- comment the ONE line inside this fact in a copy, then rerun
-- `check ResultBelongsToItsTeam` to get a counterexample trace.
fact TeamMembershipPrecondition {
  all s: Session, r: s.results | r.athlete in s.team.athletes
}
assert ResultBelongsToItsTeam {
  all s: Session, r: s.results | r.athlete in s.team.athletes
}
check ResultBelongsToItsTeam for 5 but 7 Int

-- Intentionally wrong property for counterexample demonstration.
assert DistinctTimesInSession {
  all s: Session | all disj r1, r2: s.results | r1.ms != r2.ms
}
check DistinctTimesInSession for 5 but 7 Int
