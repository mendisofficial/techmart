package lk.techmart.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {
    @Test
    void reserveReducesAvailableStock() {
        Product product = new Product("Portable SSD", "1TB drive", BigDecimal.valueOf(109.95), 10, 2);

        product.reserve(3);

        assertEquals(7, product.getAvailableQuantity());
    }

    @Test
    void reserveRejectsOverselling() {
        Product product = new Product("Portable SSD", "1TB drive", BigDecimal.valueOf(109.95), 2, 2);

        assertThrows(IllegalArgumentException.class, () -> product.reserve(3));
    }

    @Test
    void lowStockUsesReorderLevel() {
        Product product = new Product("USB-C Dock", "Docking station", BigDecimal.valueOf(89.00), 4, 5);

        assertTrue(product.isLowStock());
    }
}
