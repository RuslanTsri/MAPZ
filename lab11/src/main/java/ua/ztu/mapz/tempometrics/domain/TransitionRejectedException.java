package ua.ztu.mapz.tempometrics.domain;

public class TransitionRejectedException extends RuntimeException {
    public TransitionRejectedException(String message) {
        super(message);
    }
}
