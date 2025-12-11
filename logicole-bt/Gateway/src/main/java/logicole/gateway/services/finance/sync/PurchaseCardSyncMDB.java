package logicole.gateway.services.finance.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.finance.PurchaseCardService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "PurchaseCardSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "PurchaseCardSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "FinanceSyncMDB"),
        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrganizationRef' "
        )
})
public class PurchaseCardSyncMDB extends DataReferenceMDB<PurchaseCardService> {
    @Inject
    PurchaseCardService purchaseCardService;

    @PostConstruct
    public void postConstruct() {
        this.gatewayService = purchaseCardService;
    }
}
