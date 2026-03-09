package io.github.sergiomb.toolkit.mapping;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConditionalMapperTest {

    @Test
    void shouldMapListWhenSourceIsValid() {
        Order order = new Order(List.of(new Item("SKU-1"), new Item("SKU-2")));

        List<String> result = ConditionalMapper.of(order)
                .notNull()
                .pathList(Order::items)
                .map(items -> items.stream().map(Item::sku).toList())
                .orElse(List.of());

        assertEquals(List.of("SKU-1", "SKU-2"), result);
    }

    record Order(List<Item> items) {}
    record Item(String sku) {}
}
