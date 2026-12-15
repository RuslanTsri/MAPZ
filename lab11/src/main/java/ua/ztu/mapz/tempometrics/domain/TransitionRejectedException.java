package ua.ztu.mapz.tempometrics.domain;

/** Виняток при спробі виконати недозволений перехід або порушити охоронну умову. */
public class TransitionRejectedException extends RuntimeException {
    public TransitionRejectedException(String message) {
        super(message);
    }
}
