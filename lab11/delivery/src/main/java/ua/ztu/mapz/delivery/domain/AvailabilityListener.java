package ua.ztu.mapz.delivery.domain;

/** Дії entry/exit стану «Очікує замовлення» (Лаб. 5): позначитиДоступним() / позначитиЗайнятим(). */
public interface AvailabilityListener {
    void markAvailable(Courier courier);
    void markBusy(Courier courier);

    AvailabilityListener NONE = new AvailabilityListener() {
        @Override public void markAvailable(Courier courier) { }
        @Override public void markBusy(Courier courier) { }
    };
}
