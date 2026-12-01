package ua.ztu.mapz.delivery.domain;

import java.util.Objects;

/** Абстрактний клас «Особа» (Лаб. 2). */
public abstract class Person {
    protected String name;
    protected String phone;
    protected String email;

    protected Person(String name, String phone, String email) {
        this.name = Objects.requireNonNull(name, "імʼя");
        this.phone = Objects.requireNonNull(phone, "телефон");
        this.email = email;
    }

    /** отриматиКонтакти(): String. */
    public String getContacts() {
        return name + ", " + phone + (email == null ? "" : ", " + email);
    }

    /** оновитиТелефон(новий: String): void. */
    public void updatePhone(String newPhone) {
        this.phone = Objects.requireNonNull(newPhone, "телефон");
    }

    public String getName() { return name; }
}
