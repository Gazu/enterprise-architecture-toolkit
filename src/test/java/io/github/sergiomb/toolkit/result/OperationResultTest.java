package io.github.sergiomb.toolkit.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OperationResultTest {

    @Test
    void shouldMapSuccessValue() {
        OperationResult<Integer> result = OperationResult.success("toolkit")
                .map(String::length);

        assertTrue(result.isSuccess());
        assertEquals(7, result.orElseThrow());
    }

    @Test
    void shouldKeepFailureWhenFlatMapping() {
        OperationResult<String> result = OperationResult.failure(FailureCode.NOT_FOUND, "Resource not found");

        OperationResult<Integer> mapped = result.flatMap(value -> OperationResult.success(value.length()));

        assertTrue(mapped.isFailure());
        assertEquals(0, mapped.orElse(0));
    }
}
