package ua.ztu.mapz.delivery.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Клас «Страва» (Лаб. 2); належить меню рівно одного закладу. */
public class Dish {
    private final String name;
    private BigDecimal price;
    private final String category;
    private final Restaurant restaurant;
    private boolean available = true;

    Dish(Restaurant restaurant, String name, BigDecimal price, String category) {
        this.restaurant = Objects.requireNonNull(restaurant);
        this.name = Objects.requireNonNull(name);
        this.category = category;
        changePrice(price);
    }

    /** змінитиЦіну(нова): ціна додатна (ціна : СТРАВА → ℕ₁, лекція 10). */
    public void changePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.signum() <= 0) {
            throw new IllegalArgumentException("Ціна має бути додатною");
        }
        this.price = newPrice;
    }

    /** позначитиНедоступною(). */
    public void markUnavailable() { available = false; }

    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public String getCategory() { return category; }
    public Restaurant getRestaurant() { return restaurant; }
    public boolean isAvailable() { return available; }
}
