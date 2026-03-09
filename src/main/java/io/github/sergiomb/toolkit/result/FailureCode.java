package io.github.sergiomb.toolkit.result;

/**
 * Structured classification for operation failures.
 */
public enum FailureCode {
    VALIDATION_ERROR,
    NOT_FOUND,
    TIMEOUT,
    CONFLICT,
    EXTERNAL_SERVICE_ERROR,
    TECHNICAL_ERROR,
    UNKNOWN
}
