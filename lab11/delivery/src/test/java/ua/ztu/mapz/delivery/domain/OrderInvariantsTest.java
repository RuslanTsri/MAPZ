package ua.ztu.mapz.delivery.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Обмеження класу «Замовлення» з лекції 10, Лаб. 7 і Лаб. 8. */
class OrderInvariantsTest {
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        customer = new Customer("Олена", "+380501112233", null, "вул. Київська, 1");
        restaurant = new Restaurant("Смачно", "вул. Велика Бердичівська, 5");
    }

    @Test
    @DisplayName("В1: не більше 20 різних страв у замовленні")
    void maxTwentyItems() {
        Order order = customer.placeOrder();
        for (int i = 0; i < Order.MAX_ITEMS; i++) {
            order.addItem(restaurant.addDish("Страва " + i, new BigDecimal("10"), "інше"), 1);
        }
        Dish extra = restaurant.addDish("Зайва", new BigDecimal("10"), "інше");
        assertThrows(IllegalStateException.class, () -> order.addItem(extra, 1));
    }

    @Test
    @DisplayName("Р1 (Лаб. 8): одна страва — одна позиція")
    void noDuplicateDish() {
        Order order = customer.placeOrder();
        Dish dish = restaurant.addDish("Борщ", new BigDecimal("160"), "перші");
        order.addItem(dish, 2);
        assertThrows(IllegalStateException.class, () -> order.addItem(dish, 1));
    }

    @Test
    @DisplayName("Факт Лаб. 8: усі страви з одного закладу")
    void singleRestaurant() {
        Order order = customer.placeOrder();
        order.addItem(restaurant.addDish("Борщ", new BigDecimal("160"), "перші"), 1);
        Dish other = new Restaurant("Інший", "вул. Перемоги, 2").addDish("Суші", new BigDecimal("300"), "японська");
        assertThrows(IllegalStateException.class, () -> order.addItem(other, 1));
    }

    @Test
    @DisplayName("В2: подання на оплату лише за суми ≥ 150 грн (граничні значення 149 і 150)")
    void minimumTotalBoundary() {
        Order small = customer.placeOrder();
        small.addItem(restaurant.addDish("Чай", new BigDecimal("149"), "напої"), 1);
        assertThrows(IllegalStateException.class, small::submitForPayment);
        Order exact = customer.placeOrder();
        exact.addItem(restaurant.addDish("Обід", new BigDecimal("150"), "комплекс"), 1);
        exact.submitForPayment();
        assertEquals(OrderStatus.AWAITING_PAYMENT, exact.getStatus());
    }

    @Test
    @DisplayName("В3: скасування з «Активне» з поверненням коштів, але не з «Нове»")
    void cancellationRules() {
        Order order = customer.placeOrder();
        order.addItem(restaurant.addDish("Піца", new BigDecimal("250"), "основні"), 1);
        assertThrows(IllegalStateException.class, order::cancel);
        order.submitForPayment();
        order.pay(new Payment(new BigDecimal("250"), "картка"));
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertTrue(order.getPayment().isRefunded());
    }
}
