# OperationResult

`OperationResult` models explicit success and failure outcomes for application services, gateways, and integration logic.

## Recommended use cases

- External service calls
- Repository or gateway responses
- Application-layer orchestration

## Benefits

- Makes failure states explicit
- Reduces exception-driven control flow
- Supports functional-style composition with `map`, `flatMap`, and `fold`

## Example

```java
OperationResult<Customer> result = customerGateway.findById(customerId);

CustomerView view = result
    .map(CustomerMapper::toView)
    .orElseThrow();
```
