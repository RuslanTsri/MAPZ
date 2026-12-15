package ua.ztu.mapz.tempometrics.domain;

import java.util.UUID;

/** Абстрактний користувач системи (models/lab02_classes.puml). */
public abstract class User {
    protected final UUID id;
    protected String email;
    protected String fullName;

    protected User(UUID id, String email, String fullName) {
        this.id = id != null ? id : UUID.randomUUID();
        updateEmail(email);
        this.fullName = fullName;
    }

    public String authenticate(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        return "token-" + id + "-" + email.toLowerCase();
    }

    public void updateEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email must contain '@'");
        }
        this.email = email.trim().toLowerCase();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
}
