package ua.ztu.mapz.tempometrics.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Спортсмен (models/lab02_classes.puml). */
public class Athlete extends User {
    private final String athleteCode;
    private final LocalDate birthDate;
    private AthleteStatus participationStatus;
    private final List<Result> results = new ArrayList<>();

    public Athlete(UUID id, String email, String fullName, String athleteCode, LocalDate birthDate) {
        super(id, email, fullName);
        this.athleteCode = athleteCode;
        this.birthDate = birthDate;
        this.participationStatus = AthleteStatus.ACTIVE;
    }

    public List<Result> viewResults() {
        return Collections.unmodifiableList(results);
    }

    public void updateProfile(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
        this.fullName = fullName.trim();
    }

    public String getAthleteCode() { return athleteCode; }
    public LocalDate getBirthDate() { return birthDate; }
    public AthleteStatus getParticipationStatus() { return participationStatus; }
    public void setParticipationStatus(AthleteStatus status) { this.participationStatus = status; }
}
