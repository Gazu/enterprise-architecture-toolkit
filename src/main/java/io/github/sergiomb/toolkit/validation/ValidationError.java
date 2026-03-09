package io.github.sergiomb.toolkit.validation;

import java.util.Objects;

/**
 * Represents a single structural validation error.
 *
 * @param field logical field path, for example {@code person.address.city}
 * @param message validation message associated with the field
 */
public record ValidationError(String field, String message) {

    public ValidationError {
        Objects.requireNonNull(field, "field must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }

    public static ValidationError of(String field, String message) {
        return new ValidationError(field, message);
    }
}
