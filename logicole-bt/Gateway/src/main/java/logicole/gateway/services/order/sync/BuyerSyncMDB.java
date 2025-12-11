package logicole.gateway.services.order.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.order.BuyerService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "BuyerSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "BuyerSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "BuyerSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrganizationRef'"
        )
})
public class BuyerSyncMDB extends DataReferenceMDB<BuyerService> {
    @Inject
    private BuyerService buyerService;

    @PostConstruct
    private void setupProcessors() {
        this.gatewayService = buyerService;
    }
}
