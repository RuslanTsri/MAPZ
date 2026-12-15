package ua.ztu.mapz.tempometrics.domain;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Athlete extends User {
    private final String athleteCode;
    private final LocalDate birthDate;
    private AthleteStatus participationStatus;

    public Athlete(UUID id, String email, String fullName, String athleteCode, LocalDate birthDate) {
        super(id, email, fullName);
        this.athleteCode = athleteCode != null ? athleteCode : "A-01";
        this.birthDate = birthDate;
        this.participationStatus = AthleteStatus.ACTIVE;
    }

    public List<Result> viewResults(List<Result> allResults, UUID playerId) {
        if (allResults == null || playerId == null) return Collections.emptyList();
        return allResults.stream().filter(r -> playerId.equals(r.getPlayerId())).toList();
    }

    public void updateProfile(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Ім'я не може бути порожнім");
        }
        this.fullName = fullName.trim();
    }

    public String getAthleteCode() { return athleteCode; }
    public LocalDate getBirthDate() { return birthDate; }
    public AthleteStatus getParticipationStatus() { return participationStatus; }
    public void setParticipationStatus(AthleteStatus status) { this.participationStatus = status; }
}
