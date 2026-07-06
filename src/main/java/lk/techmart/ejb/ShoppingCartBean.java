package lk.techmart.ejb;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import lk.techmart.dto.CartItemDto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Stateful
@StatefulTimeout(value = 30, unit = TimeUnit.MINUTES)
public class ShoppingCartBean {
    private final Map<Long, Integer> items = new LinkedHashMap<>();

    @EJB
    private PerformanceMonitorBean monitor;

    @PostConstruct
    public void postConstruct() {
        monitor.record("cart.lifecycle.postConstruct", 0, true);
    }

    @PreDestroy
    public void preDestroy() {
        monitor.record("cart.lifecycle.preDestroy", 0, true);
    }

    public void addItem(Long productId, int quantity) {
        if (productId == null || quantity <= 0) {
            throw BusinessException.badRequest("Product id and positive quantity are required.");
        }
        monitor.track("cart.addItem", () -> items.merge(productId, quantity, Integer::sum));
    }

    public void removeItem(Long productId) {
        monitor.track("cart.removeItem", () -> items.remove(productId));
    }

    public List<CartItemDto> getItems() {
        return items.entrySet().stream()
                .map(entry -> new CartItemDto(entry.getKey(), entry.getValue()))
                .toList();
    }

    public void clear() {
        items.clear();
    }
}
