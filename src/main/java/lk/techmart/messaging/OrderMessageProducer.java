package lk.techmart.messaging;

import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import lk.techmart.ejb.PerformanceMonitorBean;
import lk.techmart.entity.CustomerOrder;

@Stateless
public class OrderMessageProducer {
    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "java:app/jms/OrderQueue")
    private Queue orderQueue;

    @Resource(lookup = "java:app/jms/NotificationTopic")
    private Topic notificationTopic;

    @EJB
    private PerformanceMonitorBean monitor;

    public void sendOrderCreated(CustomerOrder order) {
        monitor.track("jms.queue.orderCreated.send", () -> {
            JMSProducer producer = jmsContext.createProducer()
                    .setProperty("eventType", "ORDER_CREATED")
                    .setProperty("orderId", order.getId());

            String message = "Order " + order.getId() + " created for " + order.getCustomer().getEmail();
            producer.send(orderQueue, message);
        });
    }

    public void publishNotification(String eventType, Long orderId, String message) {
        monitor.track("jms.topic.notification.publish", () -> jmsContext.createProducer()
                .setProperty("eventType", eventType)
                .setProperty("orderId", orderId == null ? 0L : orderId)
                .send(notificationTopic, message));
    }
}
