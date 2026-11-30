package pl.pojo.tester.internal.assertion.serializable;

import pl.pojo.tester.internal.assertion.AbstractAssertionError;

public class SerializableAssertionError extends AbstractAssertionError {

    private static final String FAILED = "Could not write the instance and read it back.\n"
                                         + "Root cause is:\n"
                                         + "%s";
    private final Exception cause;

    SerializableAssertionError(final Class<?> testedClass, final Exception cause) {
        super(testedClass);
        this.cause = cause;
    }

    @Override
    protected String getErrorPrefix() {
        return String.format("Class %s has bad 'Serializable' implementation.", testedCass.getCanonicalName());
    }

    @Override
    protected String getDetailedMessage() {
        return String.format(FAILED, cause);
    }
}
