package ua.ztu.mapz.delivery.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Клас «Клієнт» (Лаб. 2); асоціація «оформлює» 1 — 0..*. */
public class Customer extends Person {
    private final String address;
    private BigDecimal bonusBalance = BigDecimal.ZERO;
    private final LocalDate registeredOn = LocalDate.now();
    private final List<Order> history = new ArrayList<>();

    public Customer(String name, String phone, String email, String address) {
        super(name, phone, email);
        this.address = address;
    }

    /** оформитиЗамовлення(): Замовлення. */
    public Order placeOrder() {
        Order order = new Order(this, address);
        history.add(order);
        return order;
    }

    /** переглянутиІсторію(): List<Замовлення>. */
    public List<Order> getHistory() { return Collections.unmodifiableList(history); }

    public void addBonus(BigDecimal amount) { bonusBalance = bonusBalance.add(amount); }
    public BigDecimal getBonusBalance() { return bonusBalance; }
    public String getAddress() { return address; }
    public LocalDate getRegisteredOn() { return registeredOn; }
}
