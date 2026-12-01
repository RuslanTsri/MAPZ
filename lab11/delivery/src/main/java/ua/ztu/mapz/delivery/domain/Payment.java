package ua.ztu.mapz.delivery.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/** Клас «Оплата» (Лаб. 2); звʼязок з замовленням «1 — 1». */
public class Payment {
    private final BigDecimal amount;
    private final String method;
    private LocalDateTime paidAt;
    private boolean refunded;

    public Payment(BigDecimal amount, String method) {
        this.amount = Objects.requireNonNull(amount);
        this.method = Objects.requireNonNull(method);
    }

    /** провестиОплату(): boolean — у цій моделі успішна, якщо сума додатна (реальний виклик шлюзу — поза моделлю). */
    public boolean process() {
        if (paidAt != null || amount.signum() <= 0) return false;
        paidAt = LocalDateTime.now();
        return true;
    }

    /** повернутиКошти(). */
    public void refund() {
        if (paidAt == null) throw new IllegalStateException("Оплату ще не проведено");
        refunded = true;
    }

    public BigDecimal getAmount() { return amount; }
    public String getMethod() { return method; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public boolean isRefunded() { return refunded; }
}
