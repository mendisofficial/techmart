package lk.techmart.dto;

import java.util.ArrayList;
import java.util.List;

public class CreateOrderRequest {
    public String customerName;
    public String customerEmail;
    public String customerPhone;
    public List<OrderItemRequest> items = new ArrayList<>();
}
