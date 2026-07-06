package lk.techmart.dto;

import lk.techmart.entity.Product;

import java.math.BigDecimal;

public class ProductDto {
    public Long id;
    public String name;
    public String description;
    public BigDecimal price;
    public int availableQuantity;
    public int reorderLevel;
    public boolean active;
    public boolean lowStock;

    public ProductDto() {
    }

    public static ProductDto from(Product product) {
        ProductDto dto = new ProductDto();
        dto.id = product.getId();
        dto.name = product.getName();
        dto.description = product.getDescription();
        dto.price = product.getPrice();
        dto.availableQuantity = product.getAvailableQuantity();
        dto.reorderLevel = product.getReorderLevel();
        dto.active = product.isActive();
        dto.lowStock = product.isLowStock();
        return dto;
    }
}
