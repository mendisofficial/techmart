package lk.techmart.dto;

import lk.techmart.entity.CustomerOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {
    public Long id;
    public Long customerId;
    public String customerName;
    public String customerEmail;
    public String status;
    public BigDecimal totalAmount;
    public LocalDateTime createdAt;
    public LocalDateTime processedAt;
    public String processingNotes;
    public List<OrderItemDto> items;

    public OrderDto() {
    }

    public static OrderDto from(CustomerOrder order) {
        OrderDto dto = new OrderDto();
        dto.id = order.getId();
        dto.customerId = order.getCustomer().getId();
        dto.customerName = order.getCustomer().getFullName();
        dto.customerEmail = order.getCustomer().getEmail();
        dto.status = order.getStatus().name();
        dto.totalAmount = order.getTotalAmount();
        dto.createdAt = order.getCreatedAt();
        dto.processedAt = order.getProcessedAt();
        dto.processingNotes = order.getProcessingNotes();
        dto.items = order.getItems().stream().map(OrderItemDto::from).toList();
        return dto;
    }
}
