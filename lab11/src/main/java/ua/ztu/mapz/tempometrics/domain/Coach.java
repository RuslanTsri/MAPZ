package ua.ztu.mapz.tempometrics.domain;

import java.util.UUID;

/** Тренер команди (models/lab02_classes.puml). */
public class Coach extends User {
    private final String coachCode;
    private boolean active;
    private int teamsCreated;

    public Coach(UUID id, String email, String fullName, String coachCode) {
        super(id, email, fullName);
        this.coachCode = coachCode;
        this.active = true;
        this.teamsCreated = 0;
    }

    public Team createTeam(String name) {
        Team team = new Team(UUID.randomUUID(), name, this.id);
        teamsCreated++;
        return team;
    }

    public String exportAnalytics(Team team) {
        return "Analytics CSV for team: " + team.getName();
    }

    public String getCoachCode() { return coachCode; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getTeamsCreated() { return teamsCreated; }
}
