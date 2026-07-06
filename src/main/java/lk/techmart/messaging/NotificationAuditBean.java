package lk.techmart.messaging;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.JMSException;
import lk.techmart.ejb.PerformanceMonitorBean;

@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:app/jms/NotificationTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic")
})
public class NotificationAuditBean implements MessageListener {
    @EJB
    private PerformanceMonitorBean monitor;

    @Override
    public void onMessage(Message message) {
        long start = System.nanoTime();
        boolean success = false;
        try {
            message.getStringProperty("eventType");
            success = true;
        } catch (JMSException exception) {
            throw new IllegalStateException("Could not read notification JMS message.", exception);
        } finally {
            monitor.record("mdb.notificationTopic.received", System.nanoTime() - start, success);
        }
    }
}
