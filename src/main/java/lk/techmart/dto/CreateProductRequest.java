package lk.techmart.dto;

import java.math.BigDecimal;

public class CreateProductRequest {
    public String name;
    public String description;
    public BigDecimal price;
    public int availableQuantity;
    public int reorderLevel;
}
