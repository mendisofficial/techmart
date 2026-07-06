package lk.techmart.dto;

import lk.techmart.entity.OrderItem;

import java.math.BigDecimal;

public class OrderItemDto {
    public Long productId;
    public String productName;
    public int quantity;
    public BigDecimal unitPrice;
    public BigDecimal lineTotal;

    public OrderItemDto() {
    }

    public static OrderItemDto from(OrderItem item) {
        OrderItemDto dto = new OrderItemDto();
        dto.productId = item.getProduct().getId();
        dto.productName = item.getProductName();
        dto.quantity = item.getQuantity();
        dto.unitPrice = item.getUnitPrice();
        dto.lineTotal = item.getLineTotal();
        return dto;
    }
}
