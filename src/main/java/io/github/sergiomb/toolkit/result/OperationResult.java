package io.github.sergiomb.toolkit.result;

import io.github.sergiomb.toolkit.result.exception.OperationResultException;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Explicit result model for application and integration operations.
 *
 * <p>{@code OperationResult} models either a successful computation with a value
 * or a structured failure with a failure code, message, and optional cause.</p>
 *
 * @param <T> success value type
 */
public sealed interface OperationResult<T>
        permits OperationResult.Success, OperationResult.Failure {

    /**
     * Folds the result into a single value by providing handlers for both branches.
     */
    <R> R fold(Function<Failure<T>, R> onFailure, Function<Success<T>, R> onSuccess);

    static <T> OperationResult<T> success(T value) {
        return new Success<>(value);
    }

    static <T> OperationResult<T> failure(FailureCode code, String message) {
        return new Failure<>(code, message, null);
    }

    static <T> OperationResult<T> failure(FailureCode code, String message, Throwable cause) {
        return new Failure<>(code, message, cause);
    }

    default boolean isSuccess() {
        return fold(failure -> false, success -> true);
    }

    default boolean isFailure() {
        return !isSuccess();
    }

    default OperationResult<T> peekSuccess(Consumer<T> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        fold(
                failure -> null,
                success -> {
                    consumer.accept(success.value());
                    return null;
                }
        );
        return this;
    }

    default OperationResult<T> peekFailure(Consumer<Failure<T>> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        fold(
                failure -> {
                    consumer.accept(failure);
                    return null;
                },
                success -> null
        );
        return this;
    }

    default OperationResult<T> peek(Consumer<OperationResult<T>> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        consumer.accept(this);
        return this;
    }

    default T orElse(T other) {
        return fold(failure -> other, Success::value);
    }

    default T orElseGet(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        return fold(failure -> supplier.get(), Success::value);
    }

    default T orElseThrow(Function<Failure<T>, ? extends RuntimeException> exceptionMapper) {
        Objects.requireNonNull(exceptionMapper, "exceptionMapper must not be null");
        return fold(
                failure -> {
                    throw exceptionMapper.apply(failure);
                },
                Success::value
        );
    }

    default T orElseThrow() {
        return orElseThrow(failure -> new OperationResultException(
                failure.code(),
                failure.message(),
                failure.cause()
        ));
    }

    default Optional<T> toOptional() {
        return fold(failure -> Optional.empty(), success -> Optional.ofNullable(success.value()));
    }

    default <U> OperationResult<U> map(Function<T, U> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return fold(
                failure -> Failure.copyOf(failure),
                success -> new Success<>(mapper.apply(success.value()))
        );
    }

    default <U> OperationResult<U> flatMap(Function<T, OperationResult<U>> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return fold(
                failure -> Failure.copyOf(failure),
                success -> Objects.requireNonNull(mapper.apply(success.value()), "mapper result must not be null")
        );
    }

    default OperationResult<T> mapFailure(Function<Failure<T>, Failure<T>> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return fold(
                failure -> Objects.requireNonNull(mapper.apply(failure), "mapped failure must not be null"),
                success -> success
        );
    }

    default <U> U recover(Function<Failure<T>, U> fallbackMapper, Function<T, U> successMapper) {
        Objects.requireNonNull(fallbackMapper, "fallbackMapper must not be null");
        Objects.requireNonNull(successMapper, "successMapper must not be null");
        return fold(fallbackMapper, success -> successMapper.apply(success.value()));
    }

    /**
     * Successful result branch.
     */
    record Success<T>(T value) implements OperationResult<T> {
        @Override
        public <R> R fold(Function<Failure<T>, R> onFailure, Function<Success<T>, R> onSuccess) {
            return onSuccess.apply(this);
        }
    }

    /**
     * Failure result branch.
     */
    record Failure<T>(FailureCode code, String message, Throwable cause) implements OperationResult<T> {
        public Failure {
            Objects.requireNonNull(code, "code must not be null");
            Objects.requireNonNull(message, "message must not be null");
        }

        static <T, U> Failure<U> copyOf(Failure<T> source) {
            return new Failure<>(source.code(), source.message(), source.cause());
        }

        @Override
        public <R> R fold(Function<Failure<T>, R> onFailure, Function<Success<T>, R> onSuccess) {
            return onFailure.apply(this);
        }
    }
}
