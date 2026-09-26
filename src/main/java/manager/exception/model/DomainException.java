package manager.exception.model;

/**
 * Shared base for client-facing domain failures.
 *
 * <p>Throw-site contract:
 * <ul>
 *   <li>API / capability / command-shape → {@link InvalidDeviceCategoryException},
 *       {@link UnsupportedCommandException} (HTTP 400)</li>
 *   <li>Wiring / registry gaps → {@link UnsupportedConfigurationException} (HTTP 501)</li>
 *   <li>Aggregate lookup → {@link ResourceNotFoundException} (HTTP 404)</li>
 *   <li>Post-validation internals (assume-valid breach) → {@link IllegalStateException} (HTTP 500),
 *       not a {@code DomainException}</li>
 *   <li>Do not throw raw {@link IllegalArgumentException} at service/encoder boundaries</li>
 * </ul>
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
