package ua.ztu.mapz.tempometrics.domain;

import java.util.UUID;

public abstract class User {
    protected final UUID id;
    protected String email;
    protected String fullName;

    protected User(UUID id, String email, String fullName) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Некоректна адреса електронної пошти");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.email = email.trim().toLowerCase();
        this.fullName = fullName != null ? fullName.trim() : "";
    }

    public String authenticate(String email) {
        if (email == null || !this.email.equalsIgnoreCase(email.trim())) {
            throw new IllegalArgumentException("Email не збігається з профілем користувача");
        }
        return "tok-" + id;
    }

    public void updateEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Некоректна адреса електронної пошти");
        }
        this.email = email.trim().toLowerCase();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
}
