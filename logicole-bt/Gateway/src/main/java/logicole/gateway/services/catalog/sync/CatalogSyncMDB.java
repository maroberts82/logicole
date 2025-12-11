package logicole.gateway.services.catalog.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.catalog.CatalogService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "CatalogSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "CatalogSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "CatalogSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'BuyerRef' " +
                        "OR UpdateType = 'CommodityCodeRef' " +
                        "OR UpdateType = 'ItemRef' " +
                        "OR UpdateType = 'SellerRef'")
})
public class CatalogSyncMDB extends DataReferenceMDB {

    @Inject
    CatalogService catalogService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = catalogService;
    }
}
