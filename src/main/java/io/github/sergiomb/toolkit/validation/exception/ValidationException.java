package io.github.sergiomb.toolkit.validation.exception;

import io.github.sergiomb.toolkit.validation.ValidationError;

import java.util.List;

/**
 * Exception thrown when one or more structural validation errors are detected.
 */
public final class ValidationException extends RuntimeException {

    private final List<ValidationError> errors;

    public ValidationException(List<ValidationError> errors) {
        super("Validation failed");
        this.errors = List.copyOf(errors);
    }

    public List<ValidationError> getErrors() {
        return errors;
    }
}
