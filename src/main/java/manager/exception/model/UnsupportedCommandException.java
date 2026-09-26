package manager.exception.model;

public class UnsupportedCommandException extends DomainException {
    public UnsupportedCommandException(String msg) {
        super(msg);
    }
}
