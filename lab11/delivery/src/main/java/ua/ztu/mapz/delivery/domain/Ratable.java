package ua.ztu.mapz.delivery.domain;

/** Інтерфейс «Оцінюваний» (Лаб. 2). */
public interface Ratable {
    /** отриматиРейтинг(): double — від 1,0 до 5,0. */
    double getRating();

    /** додатиОцінку(бали: int) — бали від 1 до 5. */
    void addRating(int points);
}
