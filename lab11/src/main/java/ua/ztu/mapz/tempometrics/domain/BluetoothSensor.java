package ua.ztu.mapz.tempometrics.domain;

import java.math.BigDecimal;

/** Адаптер Bluetooth LE сенсора часу STM32BLE (models/lab02_classes.puml). */
public class BluetoothSensor {
    private final String id;
    private final String deviceName;
    private SensorStatus connectionStatus = SensorStatus.DISCONNECTED;

    public BluetoothSensor(String id, String deviceName) {
        this.id = id;
        this.deviceName = deviceName;
    }

    public boolean connect() {
        this.connectionStatus = SensorStatus.READY;
        return true;
    }

    public BigDecimal readMeasurement() {
        if (connectionStatus != SensorStatus.READY) {
            throw new IllegalStateException("Sensor is not READY");
        }
        return new BigDecimal("3.94");
    }

    public BigDecimal retryMeasurement() {
        return readMeasurement();
    }

    public void disconnect() {
        this.connectionStatus = SensorStatus.DISCONNECTED;
    }

    public String getId() { return id; }
    public String getDeviceName() { return deviceName; }
    public SensorStatus getConnectionStatus() { return connectionStatus; }
    public void setConnectionStatus(SensorStatus connectionStatus) { this.connectionStatus = connectionStatus; }
}
