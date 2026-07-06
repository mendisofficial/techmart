package lk.techmart.config;

import jakarta.jms.JMSDestinationDefinition;
import jakarta.jms.JMSDestinationDefinitions;

@JMSDestinationDefinitions({
        @JMSDestinationDefinition(
                name = "java:app/jms/OrderQueue",
                interfaceName = "jakarta.jms.Queue",
                destinationName = "OrderQueue"
        ),
        @JMSDestinationDefinition(
                name = "java:app/jms/NotificationTopic",
                interfaceName = "jakarta.jms.Topic",
                destinationName = "NotificationTopic"
        )
})
public class MessagingResources {
}
