package ua.ztu.mapz.delivery.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Клас «ПозиціяЗамовлення» (Лаб. 2): частина композиції замовлення. */
public class OrderItem {
    private final Dish dish;
    private int quantity;
    private final BigDecimal priceAtOrder;
    private String comment;

    OrderItem(Dish dish, int quantity) {
        this.dish = Objects.requireNonNull(dish);
        this.priceAtOrder = dish.getPrice();
        changeQuantity(quantity);
    }

    /** розрахуватиВартість(). */
    public BigDecimal calculateCost() { return priceAtOrder.multiply(BigDecimal.valueOf(quantity)); }

    /** змінитиКількість(нова): кількість ≥ 1 (кошик : СТРАВА ⇸ ℕ₁). */
    public void changeQuantity(int newQuantity) {
        if (newQuantity < 1) throw new IllegalArgumentException("Кількість має бути не меншою за 1");
        this.quantity = newQuantity;
    }

    public Dish getDish() { return dish; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPriceAtOrder() { return priceAtOrder; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
