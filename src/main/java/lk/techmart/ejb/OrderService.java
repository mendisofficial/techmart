package lk.techmart.ejb;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lk.techmart.dto.CreateOrderRequest;
import lk.techmart.dto.OrderDto;
import lk.techmart.dto.OrderItemRequest;
import lk.techmart.entity.Customer;
import lk.techmart.entity.CustomerOrder;
import lk.techmart.entity.OrderItem;
import lk.techmart.entity.Product;
import lk.techmart.messaging.OrderMessageProducer;

import java.util.List;

@Stateless
public class OrderService {
    @PersistenceContext(unitName = "techmartPU")
    private EntityManager entityManager;

    @EJB
    private InventoryService inventoryService;

    @EJB
    private OrderMessageProducer messageProducer;

    @EJB
    private PerformanceMonitorBean monitor;

    public OrderDto placeOrder(CreateOrderRequest request) {
        validate(request);
        return monitor.track("order.place", () -> {
            Customer customer = findOrCreateCustomer(request);
            CustomerOrder order = new CustomerOrder(customer);

            for (OrderItemRequest itemRequest : request.items) {
                Product product = inventoryService.reserveStock(itemRequest.productId, itemRequest.quantity);
                order.addItem(new OrderItem(product, itemRequest.quantity));
            }

            entityManager.persist(order);
            entityManager.flush();
            messageProducer.sendOrderCreated(order);
            return OrderDto.from(order);
        });
    }

    public OrderDto findOrder(Long id) {
        return monitor.track("order.find", () -> {
            CustomerOrder order = entityManager.find(CustomerOrder.class, id);
            if (order == null) {
                throw BusinessException.notFound("Order " + id + " was not found.");
            }
            order.getItems().size();
            return OrderDto.from(order);
        });
    }

    public List<OrderDto> findRecentOrders() {
        return monitor.track("order.findRecent", () -> entityManager
                .createNamedQuery("CustomerOrder.findRecent", CustomerOrder.class)
                .setMaxResults(20)
                .getResultList()
                .stream()
                .peek(order -> order.getItems().size())
                .map(OrderDto::from)
                .toList());
    }

    private Customer findOrCreateCustomer(CreateOrderRequest request) {
        try {
            Customer customer = entityManager
                    .createNamedQuery("Customer.findByEmail", Customer.class)
                    .setParameter("email", request.customerEmail)
                    .getSingleResult();
            customer.setFullName(request.customerName.trim());
            customer.setPhone(request.customerPhone);
            return customer;
        } catch (NoResultException exception) {
            Customer customer = new Customer(
                    request.customerName.trim(),
                    request.customerEmail.trim().toLowerCase(),
                    request.customerPhone
            );
            entityManager.persist(customer);
            return customer;
        }
    }

    private void validate(CreateOrderRequest request) {
        if (request == null) {
            throw BusinessException.badRequest("Order request body is required.");
        }
        if (request.customerName == null || request.customerName.isBlank()) {
            throw BusinessException.badRequest("Customer name is required.");
        }
        if (request.customerEmail == null || request.customerEmail.isBlank()) {
            throw BusinessException.badRequest("Customer email is required.");
        }
        if (request.items == null || request.items.isEmpty()) {
            throw BusinessException.badRequest("At least one order item is required.");
        }
        for (OrderItemRequest item : request.items) {
            if (item.productId == null) {
                throw BusinessException.badRequest("Each item must contain a product id.");
            }
            if (item.quantity <= 0) {
                throw BusinessException.badRequest("Each item quantity must be greater than zero.");
            }
        }
    }
}
