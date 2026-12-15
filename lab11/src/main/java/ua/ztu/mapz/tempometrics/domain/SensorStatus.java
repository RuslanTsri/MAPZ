package ua.ztu.mapz.tempometrics.domain;

/** Статуси Bluetooth LE сенсора часу STM32BLE (models/lab02_classes.puml). */
public enum SensorStatus {
    DISCONNECTED,
    CONNECTING,
    READY,
    TIMEOUT
}
