# ValidationChain

`ValidationChain` is a fluent validator for structural checks at the application boundary.

## Recommended use cases

- REST request validation
- Messaging payload validation
- Input contract checks before invoking use cases

## What it does well

- Accumulates errors instead of failing on the first one
- Builds nested field paths
- Keeps presentation-layer validation readable
- Avoids repetitive null checks

## What it should not do

- Domain invariants
- Cross-aggregate rules
- Business decisions

## Example

```java
ValidationChain.ofRequired(request)
    .notBlank(CreateUserRequest::username, "username")
    .within(CreateUserRequest::address, "address", address -> address
        .notBlank(Address::street, "street")
        .notBlank(Address::city, "city"))
    .validate();
```
