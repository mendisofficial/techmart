package lk.techmart.ejb;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lk.techmart.dto.CreateProductRequest;
import lk.techmart.entity.Product;

import java.math.BigDecimal;
import java.util.List;

@Stateless
public class ProductService {
    @PersistenceContext(unitName = "techmartPU")
    private EntityManager entityManager;

    @EJB
    private PerformanceMonitorBean monitor;

    @PostConstruct
    public void postConstruct() {
        monitor.record("productService.lifecycle.postConstruct", 0, true);
    }

    @PreDestroy
    public void preDestroy() {
        monitor.record("productService.lifecycle.preDestroy", 0, true);
    }

    public List<Product> findActiveProducts() {
        return monitor.track("product.findActive", () -> entityManager
                .createNamedQuery("Product.findActive", Product.class)
                .getResultList());
    }

    public List<Product> findLowStockProducts() {
        return monitor.track("product.findLowStock", () -> entityManager
                .createNamedQuery("Product.findLowStock", Product.class)
                .getResultList());
    }

    public Product findRequired(Long id) {
        Product product = entityManager.find(Product.class, id);
        if (product == null || !product.isActive()) {
            throw BusinessException.notFound("Product " + id + " was not found.");
        }
        return product;
    }

    public Product create(CreateProductRequest request) {
        validateCreateProduct(request);
        return monitor.track("product.create", () -> {
            Product product = new Product(
                    request.name.trim(),
                    request.description,
                    request.price,
                    request.availableQuantity,
                    request.reorderLevel
            );
            entityManager.persist(product);
            return product;
        });
    }

    public Product restock(Long id, int quantity) {
        if (quantity <= 0) {
            throw BusinessException.badRequest("Restock quantity must be greater than zero.");
        }
        return monitor.track("product.restock", () -> {
            Product product = findRequired(id);
            product.restock(quantity);
            return product;
        });
    }

    private void validateCreateProduct(CreateProductRequest request) {
        if (request == null) {
            throw BusinessException.badRequest("Product request body is required.");
        }
        if (request.name == null || request.name.isBlank()) {
            throw BusinessException.badRequest("Product name is required.");
        }
        if (request.price == null || request.price.compareTo(BigDecimal.ZERO) <= 0) {
            throw BusinessException.badRequest("Product price must be greater than zero.");
        }
        if (request.availableQuantity < 0) {
            throw BusinessException.badRequest("Available quantity cannot be negative.");
        }
        if (request.reorderLevel < 0) {
            throw BusinessException.badRequest("Reorder level cannot be negative.");
        }
    }
}
