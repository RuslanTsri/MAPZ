package ua.ztu.mapz.delivery.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ua.ztu.mapz.delivery.domain.CourierEvent.*;
import static ua.ztu.mapz.delivery.domain.CourierState.*;

/** Тест-кейси ТК-01–ТК-13 з Лаб. 10 і перевірка всіх прихованих шляхів таблиці «стан × подія». */
class CourierStateMachineTest {

    /** Записує дії entry/exit стану «Очікує замовлення». */
    static class RecordingListener implements AvailabilityListener {
        int available;
        int busy;
        @Override public void markAvailable(Courier c) { available++; }
        @Override public void markBusy(Courier c) { busy++; }
    }

    private Courier courier;
    private RecordingListener listener;
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        courier = new Courier("Іван", "+380671112233", null, "велосипед", 48);
        listener = new RecordingListener();
        courier.setAvailabilityListener(listener);
        customer = new Customer("Олена", "+380501112233", null, "вул. Київська, 1");
        restaurant = new Restaurant("Смачно", "вул. Велика Бердичівська, 5");
    }

    /** Оплачене замовлення («Активне»), готове до пропозиції курʼєру. */
    private Order paidOrder() {
        Dish dish = restaurant.addDish("Борщ " + restaurant.getMenu().size(), new BigDecimal("160"), "перші страви");
        Order order = customer.placeOrder();
        order.addItem(dish, 1);
        order.submitForPayment();
        order.pay(new Payment(new BigDecimal("160"), "картка"));
        return order;
    }

    /** Переводить курʼєра в заданий стан найкоротшим шляхом діаграми станів. */
    private void driveTo(CourierState target) {
        if (target == OFFLINE) return;
        courier.startShift();
        switch (target) {
            case WAITING -> { }
            case ON_BREAK -> courier.takeBreak();
            default -> {
                courier.offerArrived(paidOrder());
                if (target == OFFER_RECEIVED) return;
                courier.accept(60, 30);
                if (target == TO_RESTAURANT) return;
                courier.pickUp();
                if (target == PICKED_UP) return;
                courier.depart();
            }
        }
    }

    @Test
    @DisplayName("ТК-01 Повний цикл доставки (T1, T2, T4, T6, T7, T8, T9, T10, T3)")
    void tk01_fullDeliveryCycle() {
        Order order = paidOrder();
        assertEquals(OFFLINE, courier.getState());
        courier.startShift();                 assertEquals(WAITING, courier.getState());
        courier.offerArrived(order);          assertEquals(OFFER_RECEIVED, courier.getState());
        courier.accept(60, 30);               assertEquals(TO_RESTAURANT, courier.getState());
        assertSame(courier, order.getCourier());
        courier.pickUp();                     assertEquals(PICKED_UP, courier.getState());
        assertEquals(OrderStatus.IN_DELIVERY, order.getStatus());
        courier.depart();                     assertEquals(TO_CUSTOMER, courier.getState());
        courier.deliver();                    assertEquals(WAITING, courier.getState());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        courier.endShift();                   assertEquals(OFFLINE, courier.getState());
        courier.dismiss();                    assertEquals(DISMISSED, courier.getState());
        assertEquals(2, listener.available, "позначитиДоступним()");
        assertEquals(2, listener.busy, "позначитиЗайнятим()");
    }

    @Test
    @DisplayName("ТК-02 Відхилення пропозиції (T4, T5)")
    void tk02_rejectOffer() {
        driveTo(WAITING);
        listener.available = 0;
        courier.offerArrived(paidOrder());
        courier.reject();
        assertEquals(WAITING, courier.getState());
        assertNull(courier.getOffer());
        assertEquals(1, listener.busy);
        assertEquals(1, listener.available);
    }

    @Test
    @DisplayName("ТК-03 Перерва з поверненням через історію (T11, T12)")
    void tk03_breakAndHistory() {
        driveTo(WAITING);
        courier.takeBreak();
        assertEquals(ON_BREAK, courier.getState());
        courier.returnFromBreak();
        assertEquals(WAITING, courier.getState());
    }

    @Test
    @DisplayName("ТК-04 Завершення зміни без замовлень і повторний вихід (T2, T10, T2)")
    void tk04_endShiftAndReenter() {
        courier.startShift();
        courier.endShift();
        assertEquals(OFFLINE, courier.getState());
        courier.startShift();
        assertEquals(WAITING, courier.getState());
    }

    @Test
    @DisplayName("ТК-05 Прийняття після відмови (T4, T5, T4, T6)")
    void tk05_acceptAfterReject() {
        driveTo(WAITING);
        courier.offerArrived(paidOrder());
        courier.reject();
        Order second = paidOrder();
        courier.offerArrived(second);
        courier.accept(60, 30);
        assertEquals(TO_RESTAURANT, courier.getState());
        assertSame(second, courier.getCurrentOrder());
    }

    @Test
    @DisplayName("ТК-06 Охоронна умова: вільний час дорівнює оцінці (40 = 40)")
    void tk06_guardBoundaryEqual() {
        driveTo(OFFER_RECEIVED);
        courier.accept(40, 40);
        assertEquals(TO_RESTAURANT, courier.getState());
    }

    @Test
    @DisplayName("ТК-07 Охоронна умова: вільного часу на 1 хв менше (39 < 40)")
    void tk07_guardBoundaryBelow() {
        driveTo(OFFER_RECEIVED);
        assertThrows(TransitionRejectedException.class, () -> courier.accept(39, 40));
        assertEquals(OFFER_RECEIVED, courier.getState());
    }

    @Test
    @DisplayName("ТК-08 Охоронна умова: вільного часу на 1 хв більше (41 > 40)")
    void tk08_guardBoundaryAbove() {
        driveTo(OFFER_RECEIVED);
        courier.accept(41, 40);
        assertEquals(TO_RESTAURANT, courier.getState());
    }

    @Test
    @DisplayName("ТК-09 Перерва під час доставки відхиляється")
    void tk09_breakWhileDelivering() {
        driveTo(TO_CUSTOMER);
        int busyBefore = listener.busy;
        assertThrows(TransitionRejectedException.class, courier::takeBreak);
        assertEquals(TO_CUSTOMER, courier.getState());
        assertEquals(busyBefore, listener.busy);
    }

    @Test
    @DisplayName("ТК-10 Підтвердження доставки без замовлення відхиляється")
    void tk10_deliverWithoutOrder() {
        driveTo(WAITING);
        assertThrows(TransitionRejectedException.class, courier::deliver);
        assertEquals(WAITING, courier.getState());
        assertEquals(0, listener.busy);
    }

    @Test
    @DisplayName("ТК-11 Пропозиція курʼєру на перерві відхиляється")
    void tk11_offerOnBreak() {
        driveTo(ON_BREAK);
        Order order = paidOrder();
        assertThrows(TransitionRejectedException.class, () -> courier.offerArrived(order));
        assertEquals(ON_BREAK, courier.getState());
        assertNull(courier.getOffer());
    }

    @Test
    @DisplayName("ТК-12 Завершення зміни з непрочитаною пропозицією відхиляється")
    void tk12_endShiftWithOffer() {
        driveTo(OFFER_RECEIVED);
        assertThrows(TransitionRejectedException.class, courier::endShift);
        assertEquals(OFFER_RECEIVED, courier.getState());
    }

    @Test
    @DisplayName("ТК-13 Оновлення координат у дорозі до закладу — внутрішній перехід (I1)")
    void tk13_internalGpsUpdate() {
        driveTo(TO_RESTAURANT);
        int available = listener.available, busy = listener.busy;
        courier.updateGps(50.25, 28.66);
        assertEquals(TO_RESTAURANT, courier.getState());
        assertEquals(50.25, courier.getLatitude());
        assertEquals(available, listener.available);
        assertEquals(busy, listener.busy);
    }

    // ---------- усі приховані шляхи таблиці «стан × подія» (Лаб. 10, розд. 3.4) ----------

    /** Дозволені пари «стан → події» за діаграмою станів (T2–T12, I1). */
    private static final Map<CourierState, Set<CourierEvent>> ALLOWED = Map.of(
            OFFLINE, EnumSet.of(START_SHIFT, DISMISS),
            WAITING, EnumSet.of(OFFER_ARRIVED, END_SHIFT, TAKE_BREAK),
            OFFER_RECEIVED, EnumSet.of(REJECT, ACCEPT),
            TO_RESTAURANT, EnumSet.of(PICK_UP, UPDATE_GPS),
            PICKED_UP, EnumSet.of(DEPART),
            TO_CUSTOMER, EnumSet.of(DELIVER),
            ON_BREAK, EnumSet.of(RETURN_FROM_BREAK));

    static Stream<Arguments> sneakPaths() {
        List<Arguments> pairs = new ArrayList<>();
        for (CourierState s : ALLOWED.keySet()) {
            for (CourierEvent e : CourierEvent.values()) {
                if (!ALLOWED.get(s).contains(e)) pairs.add(Arguments.of(s, e));
            }
        }
        return pairs.stream();
    }

    @Test
    @DisplayName("Таблиця «стан × подія»: 72 приховані шляхи")
    void sneakPathCount() {
        assertEquals(72, sneakPaths().count());
    }

    @ParameterizedTest(name = "Прихований шлях: {1} у стані {0} відхиляється")
    @MethodSource("sneakPaths")
    void sneakPathIsRejected(CourierState state, CourierEvent event) {
        driveTo(state);
        Order sample = paidOrder();
        int available = listener.available, busy = listener.busy;
        assertThrows(TransitionRejectedException.class, () -> courier.fire(event, sample));
        assertEquals(state, courier.getState());
        assertEquals(available, listener.available);
        assertEquals(busy, listener.busy);
    }
}
