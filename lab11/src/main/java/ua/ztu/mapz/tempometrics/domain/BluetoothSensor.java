package ua.ztu.mapz.tempometrics.domain;

import java.math.BigDecimal;

/** Адаптер BLE GATT-сенсора часу (STM32BLE, 5 гейтів, MTU 256). */
public class BluetoothSensor {
    public static final int EXPECTED_SENSORS = 5;
    public static final int MTU_SIZE = 256;

    private final String id;
    private final String deviceName;
    private SensorStatus connectionStatus = SensorStatus.DISCONNECTED;

    public BluetoothSensor(String id, String deviceName) {
        this.id = id != null ? id : "STM32BLE-01";
        this.deviceName = deviceName != null ? deviceName : "STM32BLE Tempo Gate";
    }

    public boolean connect() {
        this.connectionStatus = SensorStatus.READY;
        return true;
    }

    public BigDecimal readMeasurement() {
        if (connectionStatus != SensorStatus.READY) {
            throw new IllegalStateException("Сенсор не готовий до вимірювання");
        }
        return new BigDecimal("3.94");
    }

    public BigDecimal retryMeasurement() {
        if (connectionStatus != SensorStatus.READY) {
            throw new IllegalStateException("Сенсор не готовий до повторного вимірювання");
        }
        return new BigDecimal("3.88");
    }

    public void disconnect() {
        this.connectionStatus = SensorStatus.DISCONNECTED;
    }

    public String getId() { return id; }
    public String getDeviceName() { return deviceName; }
    public SensorStatus getConnectionStatus() { return connectionStatus; }
    public void setConnectionStatus(SensorStatus status) { this.connectionStatus = status; }
}
