package ua.ztu.mapz.delivery.domain;

/** Подію відхилено: у поточному стані немає переходу (прихований шлях) або хибна охоронна умова. */
public class TransitionRejectedException extends RuntimeException {
    private final CourierState state;
    private final CourierEvent event;

    public TransitionRejectedException(CourierState state, CourierEvent event, String reason) {
        super("Подію " + event + " відхилено у стані " + state + ": " + reason);
        this.state = state;
        this.event = event;
    }

    public CourierState getState() { return state; }
    public CourierEvent getEvent() { return event; }
}
