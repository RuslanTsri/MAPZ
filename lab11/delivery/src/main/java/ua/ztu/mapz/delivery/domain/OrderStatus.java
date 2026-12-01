package ua.ztu.mapz.delivery.domain;

/** Статуси замовлення — діаграма станів замовлення (лекція 8), вільний тип СТАТУС (лекція 10). */
public enum OrderStatus { NEW, AWAITING_PAYMENT, ACTIVE, IN_DELIVERY, DELIVERED, CANCELLED }
