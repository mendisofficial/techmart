package lk.techmart.dto;

public class CartItemDto {
    public Long productId;
    public int quantity;

    public CartItemDto() {
    }

    public CartItemDto(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}
