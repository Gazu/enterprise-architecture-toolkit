package io.github.sergiomb.toolkit.result.exception;

import io.github.sergiomb.toolkit.result.FailureCode;

import java.util.Objects;

/**
 * Runtime exception adapter for extracting failed {@code OperationResult} values.
 */
public final class OperationResultException extends RuntimeException {

    private final FailureCode code;

    public OperationResultException(FailureCode code, String message) {
        super(message);
        this.code = Objects.requireNonNull(code, "code must not be null");
    }

    public OperationResultException(FailureCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = Objects.requireNonNull(code, "code must not be null");
    }

    public FailureCode code() {
        return code;
    }
}
