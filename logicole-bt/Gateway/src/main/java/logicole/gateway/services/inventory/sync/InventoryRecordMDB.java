package logicole.gateway.services.inventory.sync;


import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.inventory.InventoryService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "InventoryRecordMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "InventoryRecordMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "InventoryRecordMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'ItemRef'" +
                        "OR UpdateType = 'InventorySystemRef' " +
                        "OR UpdateType = 'SellerRef' " +
                        "OR UpdateType = 'StorageLocationRef'"
        )
})
public class InventoryRecordMDB extends DataReferenceMDB {

    @Inject
    InventoryService inventoryService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = inventoryService;
    }
}
