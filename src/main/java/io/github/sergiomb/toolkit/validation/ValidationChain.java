package io.github.sergiomb.toolkit.validation;

import io.github.sergiomb.toolkit.validation.exception.ValidationException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Fluent, null-safe validator for boundary input validation.
 *
 * <p>This class is designed for request validation in controllers, adapters,
 * or messaging consumers. It accumulates structural validation errors and throws
 * a single {@link ValidationException} when {@link #validate()} is called.</p>
 *
 * <p>It is intentionally limited to structural concerns such as required fields,
 * blank strings, nested objects, and collections. Business rules should remain in
 * the application or domain layer.</p>
 *
 * @param <T> root type being validated
 */
public record ValidationChain<T>(T root, String pathPrefix, List<ValidationError> internalErrors) {

    public ValidationChain {
        pathPrefix = pathPrefix == null ? "" : pathPrefix;
        internalErrors = Objects.requireNonNull(internalErrors, "internalErrors must not be null");
    }

    public static <T> ValidationChain<T> of(T root) {
        return new ValidationChain<>(root, "", new ArrayList<>());
    }

    public static <T> ValidationChain<T> ofRequired(T root) {
        return ValidationChain.of(root).notNull("request");
    }

    public ValidationChain<T> notNull(String fieldName) {
        if (root == null) {
            internalErrors.add(error(fieldName, "must not be null"));
        }
        return this;
    }

    public ValidationChain<T> required(String fieldName) {
        return notNull(fieldName);
    }

    public <R> ValidationChain<T> notNull(Function<T, R> selector, String fieldName) {
        if (root == null) {
            return this;
        }

        if (safeGet(selector) == null) {
            internalErrors.add(error(fieldName, "must not be null"));
        }
        return this;
    }

    public ValidationChain<T> notBlank(Function<T, String> selector, String fieldName) {
        if (root == null) {
            return this;
        }

        String value = safeGet(selector);
        if (value == null || value.isBlank()) {
            internalErrors.add(error(fieldName, "must not be blank"));
        }
        return this;
    }

    public <R extends Collection<?>> ValidationChain<T> notEmpty(Function<T, R> selector, String fieldName) {
        if (root == null) {
            return this;
        }

        Collection<?> value = safeGet(selector);
        if (value == null || value.isEmpty()) {
            internalErrors.add(error(fieldName, "must not be empty"));
        }
        return this;
    }

    public <R> ValidationChain<T> matches(Function<T, R> selector,
                                          Predicate<R> rule,
                                          String fieldName,
                                          String message) {
        Objects.requireNonNull(rule, "rule must not be null");
        if (root == null) {
            return this;
        }

        R value = safeGet(selector);
        if (value == null || !rule.test(value)) {
            internalErrors.add(error(fieldName, message));
        }
        return this;
    }

    public ValidationChain<T> when(Predicate<T> condition, Consumer<ValidationChain<T>> consumer) {
        Objects.requireNonNull(condition, "condition must not be null");
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (root != null && condition.test(root)) {
            consumer.accept(this);
        }
        return this;
    }

    public <R> ValidationChain<T> within(Function<T, R> selector,
                                         String fieldName,
                                         Consumer<ValidationChain<R>> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (root == null) {
            return this;
        }

        R nested = safeGet(selector);
        if (nested == null) {
            internalErrors.add(error(fieldName, "must not be null"));
            return this;
        }

        consumer.accept(new ValidationChain<>(nested, concatPath(fieldName), internalErrors));
        return this;
    }

    public <R> ValidationChain<T> withinOptional(Function<T, R> selector,
                                                 String fieldName,
                                                 Consumer<ValidationChain<R>> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (root == null) {
            return this;
        }

        R nested = safeGet(selector);
        if (nested != null) {
            consumer.accept(new ValidationChain<>(nested, concatPath(fieldName), internalErrors));
        }
        return this;
    }

    public <E> ValidationChain<T> withinEach(Function<T, ? extends Collection<E>> selector,
                                             String fieldName,
                                             Consumer<ValidationChain<E>> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (root == null) {
            return this;
        }

        Collection<E> elements = safeGet(selector);
        if (elements == null) {
            internalErrors.add(error(fieldName, "must not be null"));
            return this;
        }
        if (elements.isEmpty()) {
            internalErrors.add(error(fieldName, "must not be empty"));
            return this;
        }

        int index = 0;
        for (E element : elements) {
            String indexedPath = fieldName + "[" + index + "]";
            if (element == null) {
                internalErrors.add(error(indexedPath, "must not be null"));
            } else {
                consumer.accept(new ValidationChain<>(element, concatPath(indexedPath), internalErrors));
            }
            index++;
        }
        return this;
    }

    public <E> ValidationChain<T> withinEachOptional(Function<T, ? extends Collection<E>> selector,
                                                     String fieldName,
                                                     Consumer<ValidationChain<E>> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (root == null) {
            return this;
        }

        Collection<E> elements = safeGet(selector);
        if (elements == null || elements.isEmpty()) {
            return this;
        }

        int index = 0;
        for (E element : elements) {
            String indexedPath = fieldName + "[" + index + "]";
            if (element == null) {
                internalErrors.add(error(indexedPath, "must not be null"));
            } else {
                consumer.accept(new ValidationChain<>(element, concatPath(indexedPath), internalErrors));
            }
            index++;
        }
        return this;
    }

    public List<ValidationError> errors() {
        return List.copyOf(internalErrors);
    }

    public boolean isValid() {
        return internalErrors.isEmpty();
    }

    public void validate() {
        if (!internalErrors.isEmpty()) {
            throw new ValidationException(internalErrors);
        }
    }

    private <R> R safeGet(Function<T, R> selector) {
        Objects.requireNonNull(selector, "selector must not be null");
        try {
            return selector.apply(root);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private ValidationError error(String field, String message) {
        String resolvedField = (field == null || field.isBlank()) ? pathPrefix : concatPath(field);
        return ValidationError.of(resolvedField, message);
    }

    private String concatPath(String field) {
        if (pathPrefix.isBlank()) {
            return field;
        }
        return pathPrefix + "." + field;
    }
}
