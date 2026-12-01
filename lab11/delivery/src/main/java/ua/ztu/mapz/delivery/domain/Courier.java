package ua.ztu.mapz.delivery.domain;

import java.util.Objects;

/**
 * Клас «Курʼєр» (Лаб. 2) з поведінкою за діаграмою станів (Лаб. 5)
 * та обмеженнями Z-специфікації «Диспетчерська» (Лаб. 7).
 * Атрибут статусДоступності: boolean замінено похідним isAvailable() (розбіжність Р4, Лаб. 8).
 */
public class Courier extends Person implements Ratable {
    /** Мінімальний рейтинг для отримання пропозицій, у десятих частках (мінРейтинг = 35, Лаб. 7). */
    public static final int MIN_RATING_TENTHS = 35;

    private final String transport;
    private int ratingSum;      // сума оцінок у десятих частках
    private int ratingCount;
    private CourierState state = CourierState.OFFLINE;
    private CourierState historyState = CourierState.WAITING; // псевдостан історії H
    private Order offer;          // пропозиція: КУРʼЄР ⤔ ЗАМОВЛЕННЯ
    private Order currentOrder;   // призначення: ЗАМОВЛЕННЯ ⤔ КУРʼЄР
    private double latitude;
    private double longitude;
    private AvailabilityListener listener = AvailabilityListener.NONE;

    public Courier(String name, String phone, String email, String transport, int initialRatingTenths) {
        super(name, phone, email);
        if (initialRatingTenths < 10 || initialRatingTenths > 50) {
            throw new IllegalArgumentException("Рейтинг має бути від 1,0 до 5,0");
        }
        this.transport = Objects.requireNonNull(transport, "транспорт");
        this.ratingSum = initialRatingTenths;
        this.ratingCount = 1;
    }

    public void setAvailabilityListener(AvailabilityListener listener) {
        this.listener = Objects.requireNonNull(listener);
    }

    // ---------- переходи діаграми станів ----------

    /** T2 увійтиНаЗміну(): Офлайн → На зміні (початковий підстан — Очікує замовлення). */
    public void startShift() {
        require(CourierEvent.START_SHIFT, CourierState.OFFLINE);
        enterWaiting();
    }

    /** T3 звільнити(): Офлайн → кінцевий стан. */
    public void dismiss() {
        require(CourierEvent.DISMISS, CourierState.OFFLINE);
        state = CourierState.DISMISSED;
    }

    /** T4 пропозиціяНадійшла(з): Очікує → Отримав пропозицію; правило П4 Лаб. 7 — рейтинг ≥ 3,5. */
    public void offerArrived(Order order) {
        require(CourierEvent.OFFER_ARRIVED, CourierState.WAITING);
        Objects.requireNonNull(order, "замовлення");
        if (getRatingTenths() < MIN_RATING_TENTHS) {
            throw new TransitionRejectedException(state, CourierEvent.OFFER_ARRIVED, "рейтинг нижчий за 3,5");
        }
        exitWaiting();
        offer = order;
        state = CourierState.OFFER_RECEIVED;
    }

    /** T5 відхилив(): Отримав пропозицію → Очікує. */
    public void reject() {
        require(CourierEvent.REJECT, CourierState.OFFER_RECEIVED);
        offer = null;
        enterWaiting();
    }

    /**
     * T6 прийняв() [є вільний час]: Отримав пропозицію → Прямує до закладу.
     * Уточнена охоронна умова (Лаб. 10, розд. 3.5): доКінцяЗміни ≥ оцінкаДоставки.
     */
    public void accept(int minutesToShiftEnd, int estimatedDeliveryMinutes) {
        require(CourierEvent.ACCEPT, CourierState.OFFER_RECEIVED);
        if (minutesToShiftEnd < estimatedDeliveryMinutes) {
            throw new TransitionRejectedException(state, CourierEvent.ACCEPT, "немає вільного часу");
        }
        offer.assignCourier(this);
        currentOrder = offer;
        offer = null;
        state = CourierState.TO_RESTAURANT;
    }

    /** I1 оновитиGPS(): внутрішній перехід стану «Прямує до закладу» (без exit/entry). */
    public void updateGps(double lat, double lon) {
        require(CourierEvent.UPDATE_GPS, CourierState.TO_RESTAURANT);
        this.latitude = lat;
        this.longitude = lon;
    }

    /** T7 забравЗамовлення(): Прямує до закладу → Забрав замовлення; замовлення переходить у «ВДорозі». */
    public void pickUp() {
        require(CourierEvent.PICK_UP, CourierState.TO_RESTAURANT);
        currentOrder.markInDelivery();
        state = CourierState.PICKED_UP;
    }

    /** T8 вирушив(): Забрав замовлення → Прямує до клієнта. */
    public void depart() {
        require(CourierEvent.DEPART, CourierState.PICKED_UP);
        state = CourierState.TO_CUSTOMER;
    }

    /** T9 доставив() (на діаграмі класів — підтвердитиДоставку()): Прямує до клієнта → Очікує. */
    public void deliver() {
        require(CourierEvent.DELIVER, CourierState.TO_CUSTOMER);
        currentOrder.markDelivered();
        currentOrder = null;
        enterWaiting();
    }

    /** T10 завершитиЗміну(): Очікує → Офлайн. */
    public void endShift() {
        require(CourierEvent.END_SHIFT, CourierState.WAITING);
        exitWaiting();
        state = CourierState.OFFLINE;
    }

    /** T11 взятиПерерву(): Очікує → Перерва; запамʼятовуємо підстан для псевдостану історії. */
    public void takeBreak() {
        require(CourierEvent.TAKE_BREAK, CourierState.WAITING);
        historyState = state;
        exitWaiting();
        state = CourierState.ON_BREAK;
    }

    /** T12 повернутисяЗПерерви(): Перерва → H (останній активний підстан «На зміні»). */
    public void returnFromBreak() {
        require(CourierEvent.RETURN_FROM_BREAK, CourierState.ON_BREAK);
        if (historyState == CourierState.WAITING) {
            enterWaiting();
        } else {
            state = historyState;
        }
    }

    /**
     * Узагальнений вхід для подій без параметрів (використовується в тестах прихованих шляхів).
     * Для ACCEPT береться достатній вільний час, для OFFER_ARRIVED — передане замовлення.
     */
    public void fire(CourierEvent event, Order sampleOrder) {
        switch (event) {
            case START_SHIFT -> startShift();
            case DISMISS -> dismiss();
            case OFFER_ARRIVED -> offerArrived(sampleOrder);
            case REJECT -> reject();
            case ACCEPT -> accept(60, 30);
            case PICK_UP -> pickUp();
            case DEPART -> depart();
            case DELIVER -> deliver();
            case END_SHIFT -> endShift();
            case TAKE_BREAK -> takeBreak();
            case RETURN_FROM_BREAK -> returnFromBreak();
            case UPDATE_GPS -> updateGps(0, 0);
        }
    }

    // ---------- допоміжне ----------

    private void require(CourierEvent event, CourierState expected) {
        if (state != expected) {
            throw new TransitionRejectedException(state, event, "немає переходу");
        }
    }

    private void enterWaiting() {
        state = CourierState.WAITING;
        listener.markAvailable(this);      // entry / позначитиДоступним()
    }

    private void exitWaiting() {
        listener.markBusy(this);           // exit / позначитиЗайнятим()
    }

    // ---------- Оцінюваний ----------

    @Override
    public double getRating() {
        return getRatingTenths() / 10.0;
    }

    public int getRatingTenths() {
        return Math.round((float) ratingSum / ratingCount);
    }

    @Override
    public void addRating(int points) {
        if (points < 1 || points > 5) {
            throw new IllegalArgumentException("Оцінка має бути від 1 до 5");
        }
        ratingSum += points * 10;
        ratingCount++;
    }

    // ---------- запити ----------

    /** Похідний атрибут /доступний (замість статусДоступності). */
    public boolean isAvailable() { return state == CourierState.WAITING; }
    public CourierState getState() { return state; }
    public Order getOffer() { return offer; }
    public Order getCurrentOrder() { return currentOrder; }
    public String getTransport() { return transport; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
