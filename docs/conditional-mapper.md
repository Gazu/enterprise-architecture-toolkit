# ConditionalMapper

`ConditionalMapper` provides a small fluent API to map complex structures only when the source path is valid.

## Recommended use cases

- DTO to command conversion
- Safe navigation across nested objects
- Defensive extraction of lists and collections

## Benefits

- Reduces nested `if` statements
- Keeps mapping logic compact
- Preserves null-safety without excessive boilerplate

## Example

```java
List<String> codes = ConditionalMapper.of(order)
    .notNull()
    .pathList(Order::items)
    .map(items -> items.stream().map(Item::code).toList())
    .orElse(List.of());
```
