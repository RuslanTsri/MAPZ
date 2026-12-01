package ua.ztu.mapz.delivery.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Клас «Заклад» (Лаб. 2): реалізує «Оцінюваний», агрегує страви меню. */
public class Restaurant implements Ratable {
    private final String name;
    private final String address;
    private final List<Dish> menu = new ArrayList<>();
    private int ratingSum = 50;
    private int ratingCount = 1;

    public Restaurant(String name, String address) {
        this.name = Objects.requireNonNull(name);
        this.address = Objects.requireNonNull(address);
    }

    /** додатиСтраву(с): у Лаб. 2 параметр — Страва; тут заклад створює страву, щоб вона мала рівно один заклад. */
    public Dish addDish(String dishName, BigDecimal price, String category) {
        Dish dish = new Dish(this, dishName, price, category);
        menu.add(dish);
        return dish;
    }

    /** оновитиМеню(): прибирає недоступні страви. */
    public void updateMenu() { menu.removeIf(d -> !d.isAvailable()); }

    public List<Dish> getMenu() { return Collections.unmodifiableList(menu); }
    public String getName() { return name; }
    public String getAddress() { return address; }

    @Override public double getRating() { return Math.round((float) ratingSum / ratingCount) / 10.0; }

    @Override public void addRating(int points) {
        if (points < 1 || points > 5) throw new IllegalArgumentException("Оцінка має бути від 1 до 5");
        ratingSum += points * 10;
        ratingCount++;
    }
}
