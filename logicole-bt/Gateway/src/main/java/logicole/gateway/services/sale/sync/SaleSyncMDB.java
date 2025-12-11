package logicole.gateway.services.sale.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.sale.SellerService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "SaleSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "SaleSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "SaleSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'SellerRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'BuyerRef'"
        )
})
public class SaleSyncMDB extends DataReferenceMDB<SellerService> {
    @Inject
    SellerService sellerService;

    @PostConstruct
    protected void setupProcessors() {
        this.gatewayService = sellerService;
    }
}
