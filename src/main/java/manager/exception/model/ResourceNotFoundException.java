package manager.exception.model;

public class ResourceNotFoundException extends DomainException {
    public ResourceNotFoundException(String msg) {
        super(msg);
    }
}
