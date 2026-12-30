package com.inventorymanagementsystem;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreWorkflowServiceTest {
    private final StoreWorkflowService service = new StoreWorkflowService(() -> {
        throw new AssertionError("Invalid input must be rejected before opening a database connection.");
    });

    @Test
    void rejectsZeroRestockBeforeConnecting() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addStock("ITEM-1", "Item", "Category", BigDecimal.ONE, 0));
    }

    @Test
    void rejectsEmptyOrderBeforeConnecting() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createOrder(Collections.emptyMap(), null));
    }

    @Test
    void rejectsNonPositiveOrderQuantityBeforeConnecting() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createOrder(Collections.singletonMap("ITEM-1", -1), null));
    }

    @Test
    void rejectsInvalidReportMonthBeforeConnecting() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getMonthlySummary(2026, 13));
    }
}
