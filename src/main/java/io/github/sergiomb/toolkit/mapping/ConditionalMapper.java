package io.github.sergiomb.toolkit.mapping;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Fluent, null-safe helper for guarded object mapping.
 *
 * <p>The mapper follows a short-circuit model: once a validation step fails,
 * the chain becomes invalid and subsequent operations are skipped.</p>
 *
 * @param value current wrapped value
 * @param valid indicates whether the chain is still valid
 * @param <T> current wrapped type
 */
public record ConditionalMapper<T>(T value, boolean valid) {

    private static final ConditionalMapper<?> EMPTY = new ConditionalMapper<>(null, false);

    public ConditionalMapper {
        if (!valid && value != null) {
            throw new IllegalStateException(
                    "Invariant violated: an invalid mapper cannot hold a non-null value");
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> ConditionalMapper<T> empty() {
        return (ConditionalMapper<T>) EMPTY;
    }

    public static <T> ConditionalMapper<T> of(T value) {
        return new ConditionalMapper<>(value, true);
    }

    private static <T> ConditionalMapper<T> fromNullable(T value) {
        return value != null ? new ConditionalMapper<>(value, true) : empty();
    }

    public ConditionalMapper<T> notNull() {
        return valid && value != null ? this : empty();
    }

    public ConditionalMapper<T> matches(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");

        if (!valid || value == null) {
            return empty();
        }

        return predicate.test(value) ? this : empty();
    }

    public ConditionalMapper<T> notEmptyList(Function<? super T, ? extends List<?>> selector) {
        Objects.requireNonNull(selector, "selector must not be null");

        if (!valid || value == null) {
            return empty();
        }

        List<?> list = selector.apply(value);
        return (list != null && !list.isEmpty()) ? this : empty();
    }

    public <E> ConditionalMapper<Collection<E>> notEmptyCollection(
            Function<? super T, ? extends Collection<E>> selector) {
        Objects.requireNonNull(selector, "selector must not be null");

        if (!valid || value == null) {
            return empty();
        }

        Collection<E> collection = selector.apply(value);
        return (collection != null && !collection.isEmpty())
                ? new ConditionalMapper<>(collection, true)
                : empty();
    }

    public ConditionalMapper<T> peek(Consumer<? super T> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");

        if (valid && value != null) {
            consumer.accept(value);
        }

        return this;
    }

    public <R> ConditionalMapper<R> path(Function<? super T, ? extends R> accessor) {
        Objects.requireNonNull(accessor, "accessor must not be null");

        if (!valid || value == null) {
            return empty();
        }

        return fromNullable(accessor.apply(value));
    }

    public <E> ConditionalMapper<List<E>> pathList(Function<? super T, ? extends List<E>> accessor) {
        Objects.requireNonNull(accessor, "accessor must not be null");

        if (!valid || value == null) {
            return empty();
        }

        List<E> list = accessor.apply(value);
        return (list != null && !list.isEmpty())
                ? new ConditionalMapper<>(list, true)
                : empty();
    }

    public <R> ConditionalMapper<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");

        if (!valid || value == null) {
            return empty();
        }

        return fromNullable(mapper.apply(value));
    }

    public T orElse(T fallback) {
        return valid ? value : fallback;
    }

    public T orElseGet(Supplier<? extends T> fallbackSupplier) {
        Objects.requireNonNull(fallbackSupplier, "fallbackSupplier must not be null");
        return valid ? value : fallbackSupplier.get();
    }

    public T orNull() {
        return valid ? value : null;
    }
}
