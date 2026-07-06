package lk.techmart.messaging;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.JMSException;
import lk.techmart.ejb.OrderProcessingService;
import lk.techmart.ejb.PerformanceMonitorBean;

@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:app/jms/OrderQueue"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue")
})
public class OrderMessageBean implements MessageListener {
    @EJB
    private OrderProcessingService orderProcessingService;

    @EJB
    private PerformanceMonitorBean monitor;

    @Override
    public void onMessage(Message message) {
        long start = System.nanoTime();
        boolean success = false;
        try {
            Long orderId = message.getLongProperty("orderId");
            orderProcessingService.processOrderAsync(orderId);
            success = true;
        } catch (JMSException exception) {
            throw new IllegalStateException("Could not read order JMS message.", exception);
        } finally {
            monitor.record("mdb.orderMessage.received", System.nanoTime() - start, success);
        }
    }
}
