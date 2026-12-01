package ua.ztu.mapz.delivery.domain;

/**
 * Стани курʼєра — діаграма станів Лаб. 5 (вільний тип СТАНКУРʼЄРА у Z-специфікації Лаб. 7).
 * Складений стан «На зміні» розгорнуто: його підстани — WAITING … TO_CUSTOMER.
 */
public enum CourierState {
    /** Офлайн. */
    OFFLINE,
    /** Очікує замовлення (entry / позначитиДоступним(), exit / позначитиЗайнятим()). */
    WAITING,
    /** Отримав пропозицію. */
    OFFER_RECEIVED,
    /** Прямує до закладу (внутрішній перехід оновитиGPS()). */
    TO_RESTAURANT,
    /** Забрав замовлення. */
    PICKED_UP,
    /** Прямує до клієнта. */
    TO_CUSTOMER,
    /** Перерва. */
    ON_BREAK,
    /** Кінцевий стан після звільнити(). */
    DISMISSED;

    /** Робочі стани: курʼєр має призначене замовлення (інваріант Лаб. 7, рядок 3). */
    public boolean isWorking() {
        return this == TO_RESTAURANT || this == PICKED_UP || this == TO_CUSTOMER;
    }

    /** Підстани складеного стану «На зміні». */
    public boolean isOnShift() {
        return this == WAITING || this == OFFER_RECEIVED || isWorking();
    }
}
