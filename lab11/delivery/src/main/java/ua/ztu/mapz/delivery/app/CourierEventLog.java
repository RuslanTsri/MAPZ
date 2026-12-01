package ua.ztu.mapz.delivery.app;

import java.util.List;

/** Журнал переходів курʼєрів (модуль «Доставка» → БД доставки, діаграма контейнерів Лаб. 9). */
public interface CourierEventLog {
    void append(String courierId, String event, String newState);
    List<String> history(String courierId);
}
