package logicole.gateway.services.order.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.order.CartService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "CartSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "CartSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "CartSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'BuyerRef' " +
                        "OR UpdateType = 'OrganizationRef'"
        )
})
public class CartSyncMDB extends DataReferenceMDB<CartService> {
    @Inject
    private CartService cartService;

    @PostConstruct
    private void setupProcessors() {
        this.gatewayService = cartService;
    }
}
