package ua.ztu.mapz.delivery.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Клас «Замовлення» (Лаб. 2).
 * Обмеження: не більше 20 різних страв (лекція 10, В1), одна страва — одна позиція (Лаб. 8, Р1),
 * усі страви з одного закладу (Лаб. 8, факт ОдинЗакладНаЗамовлення),
 * подання на оплату — лише за суми ≥ 150 грн (лекція 10, В2), статуси — за діаграмою станів лекції 8.
 */
public class Order {
    public static final int MAX_ITEMS = 20;
    public static final BigDecimal MIN_TOTAL = new BigDecimal("150");

    private final Customer customer;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final String deliveryAddress;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.NEW;
    private Courier courier;
    private Payment payment;

    Order(Customer customer, String deliveryAddress) {
        this.customer = Objects.requireNonNull(customer);
        this.deliveryAddress = Objects.requireNonNull(deliveryAddress);
    }

    /** Схема ДодатиПозицію (лекція 10): лише в статусі «Нове», без повтору страви, не більше 20 страв. */
    public OrderItem addItem(Dish dish, int quantity) {
        requireStatus(OrderStatus.NEW);
        if (items.size() >= MAX_ITEMS) throw new IllegalStateException("Ліміт позицій вичерпано");
        if (items.stream().anyMatch(i -> i.getDish() == dish)) throw new IllegalStateException("Страву вже додано");
        if (!items.isEmpty() && items.get(0).getDish().getRestaurant() != dish.getRestaurant()) {
            throw new IllegalStateException("Усі страви замовлення мають бути з одного закладу");
        }
        OrderItem item = new OrderItem(dish, quantity);
        items.add(item);
        return item;
    }

    /** розрахуватиСуму(): сума цін позицій без доставки (рішення лекції 10, В2). */
    public BigDecimal calculateTotal() {
        return items.stream().map(OrderItem::calculateCost).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** ПодатиНаОплату (лекція 10): Нове → ОчікуєОплати, якщо є позиції й сума ≥ 150. */
    public void submitForPayment() {
        requireStatus(OrderStatus.NEW);
        if (items.isEmpty()) throw new IllegalStateException("Порожнє замовлення");
        if (calculateTotal().compareTo(MIN_TOTAL) < 0) throw new IllegalStateException("Сума менша за 150 грн");
        status = OrderStatus.AWAITING_PAYMENT;
    }

    /** Оплата замовлення: ОчікуєОплати → Активне. */
    public void pay(Payment newPayment) {
        requireStatus(OrderStatus.AWAITING_PAYMENT);
        if (newPayment.getAmount().compareTo(calculateTotal()) != 0) throw new IllegalArgumentException("Сума оплати не збігається");
        if (!newPayment.process()) throw new IllegalStateException("Оплату не проведено");
        payment = newPayment;
        status = OrderStatus.ACTIVE;
    }

    /** скасувати(): з «ОчікуєОплати» або «Активне», доки курʼєра не призначено (лекція 10, В3). */
    public void cancel() {
        if ((status != OrderStatus.AWAITING_PAYMENT && status != OrderStatus.ACTIVE) || courier != null) {
            throw new IllegalStateException("Скасування неможливе у статусі " + status);
        }
        if (payment != null) payment.refund();
        status = OrderStatus.CANCELLED;
    }

    void assignCourier(Courier c) {
        requireStatus(OrderStatus.ACTIVE);
        if (courier != null) throw new IllegalStateException("Курʼєра вже призначено");
        courier = Objects.requireNonNull(c);
    }

    void markInDelivery() {
        requireStatus(OrderStatus.ACTIVE);
        status = OrderStatus.IN_DELIVERY;
    }

    void markDelivered() {
        requireStatus(OrderStatus.IN_DELIVERY);
        status = OrderStatus.DELIVERED;
    }

    private void requireStatus(OrderStatus expected) {
        if (status != expected) throw new IllegalStateException("Очікувався статус " + expected + ", фактичний " + status);
    }

    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public OrderStatus getStatus() { return status; }
    public Courier getCourier() { return courier; }
    public Payment getPayment() { return payment; }
    public Customer getCustomer() { return customer; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
