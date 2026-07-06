package lk.techmart.ejb;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.EJB;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import lk.techmart.entity.Product;

import java.util.List;

@Singleton
@Startup
@ConcurrencyManagement(ConcurrencyManagementType.CONTAINER)
public class InventoryService {
    @PersistenceContext(unitName = "techmartPU")
    private EntityManager entityManager;

    @EJB
    private PerformanceMonitorBean monitor;

    @PostConstruct
    public void postConstruct() {
        monitor.record("inventory.lifecycle.postConstruct", 0, true);
    }

    @PreDestroy
    public void preDestroy() {
        monitor.record("inventory.lifecycle.preDestroy", 0, true);
    }

    @Lock(LockType.WRITE)
    public Product reserveStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw BusinessException.badRequest("Order quantity must be greater than zero.");
        }
        return monitor.track("inventory.reserveStock", () -> {
            Product product = entityManager.find(Product.class, productId, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
            if (product == null || !product.isActive()) {
                throw BusinessException.notFound("Product " + productId + " was not found.");
            }
            try {
                product.reserve(quantity);
            } catch (IllegalArgumentException exception) {
                throw BusinessException.conflict(exception.getMessage());
            }
            return product;
        });
    }

    @Lock(LockType.READ)
    public List<Product> findLowStockProducts() {
        return monitor.track("inventory.findLowStock", () -> entityManager
                .createNamedQuery("Product.findLowStock", Product.class)
                .getResultList());
    }
}
