package logicole.gateway.services.order.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.order.OrderService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "OrderSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "OrderSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "OrderSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrderItemRef' " +
                        "OR UpdateType = 'OrderInformationRef' " +
                        "OR UpdateType = 'OrganizationRef'"
        ),
})
public class OrderSyncMDB extends DataReferenceMDB<OrderService> {
    @Inject
    private OrderService orderService;

    @PostConstruct
    private void setupProcessors() {
        this.gatewayService = orderService;
    }
}
