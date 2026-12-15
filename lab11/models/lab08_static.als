module tempo_static

abstract sig User {}
sig Coach, Athlete extends User {}

abstract sig ExternalDevice {}
one sig BluetoothSensor, ExpoUpdates extends ExternalDevice {}

sig Team {
  coach: one Coach,
  players: set Athlete
}

sig TrainingSession {
  team: one Team,
  results: set Result
}

sig Result {
  player: one Athlete,
  sensor: one BluetoothSensor,
  fullTime: one Int,
  gatesCount: one Int
}

sig SyncRecord {
  result: one Result
}

fact PlayerInAtMostOneTeam {
  all a: Athlete | lone players.a
}

fact ResultInExactlyOneSession {
  all r: Result | one results.r
}

fact AtMostOneSyncRecordPerResult {
  all r: Result | lone result.r
}

fact OneSensorPerSession {
  all s: TrainingSession | lone s.results.sensor
}

fact MeasurementBounds {
  all r: Result | r.fullTime > 0 and r.gatesCount >= 0 and r.gatesCount <= 8
}

pred SessionWithTwoResults {
  some s: TrainingSession | #s.results = 2 and #s.team.players >= 2
}
run SessionWithTwoResults for 4 but 7 Int expect 1

pred SyncedResultExists {
  some sr: SyncRecord | sr.result in TrainingSession.results
}
run SyncedResultExists for 4 but 7 Int expect 1

assert ResultNotInTwoSessions {
  all disj s1, s2: TrainingSession | no s1.results & s2.results
}
check ResultNotInTwoSessions for 4 but 7 Int expect 0

assert PlayerNotInTwoTeams {
  all disj t1, t2: Team | no t1.players & t2.players
}
check PlayerNotInTwoTeams for 4 but 7 Int expect 0

-- Counterexample check: two results in the same session may have identical fullTime
assert DistinctTimesInSession {
  all s: TrainingSession | all disj r1, r2: s.results | r1.fullTime != r2.fullTime
}
check DistinctTimesInSession for 4 but 7 Int expect 1
