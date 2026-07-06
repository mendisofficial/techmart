package lk.techmart.ejb;

import jakarta.ejb.AsyncResult;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import lk.techmart.dto.OrderDto;
import lk.techmart.entity.CustomerOrder;
import lk.techmart.entity.OrderStatus;
import lk.techmart.messaging.OrderMessageProducer;

import java.util.concurrent.Future;

@Stateless
public class OrderProcessingService {
    @PersistenceContext(unitName = "techmartPU")
    private EntityManager entityManager;

    @EJB
    private PerformanceMonitorBean monitor;

    @EJB
    private OrderMessageProducer messageProducer;

    @Asynchronous
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public Future<OrderDto> processOrderAsync(Long orderId) {
        long start = System.nanoTime();
        boolean success = false;
        try {
            CustomerOrder order = entityManager.find(CustomerOrder.class, orderId, LockModeType.OPTIMISTIC);
            if (order == null) {
                throw BusinessException.notFound("Order " + orderId + " was not found.");
            }
            if (order.getStatus() == OrderStatus.CONFIRMED) {
                success = true;
                return new AsyncResult<>(OrderDto.from(order));
            }

            order.markProcessing();
            simulatePaymentAndWarehouseChecks();
            order.markConfirmed("Payment validated, inventory reserved, and warehouse notification queued.");
            messageProducer.publishNotification(
                    "ORDER_CONFIRMED",
                    order.getId(),
                    "Order " + order.getId() + " confirmed for customer " + order.getCustomer().getEmail()
            );
            success = true;
            return new AsyncResult<>(OrderDto.from(order));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            markOrderFailed(orderId, "Asynchronous processing was interrupted.");
            throw new IllegalStateException("Order processing interrupted.", exception);
        } catch (RuntimeException exception) {
            markOrderFailed(orderId, exception.getMessage());
            throw exception;
        } finally {
            monitor.record("order.processAsync", System.nanoTime() - start, success);
        }
    }

    private void simulatePaymentAndWarehouseChecks() throws InterruptedException {
        Thread.sleep(150);
    }

    private void markOrderFailed(Long orderId, String notes) {
        CustomerOrder order = entityManager.find(CustomerOrder.class, orderId);
        if (order != null && order.getStatus() != OrderStatus.CONFIRMED) {
            order.markFailed(notes == null ? "Processing failed." : notes);
        }
    }
}
