package logicole.gateway.services.abi.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.abi.item.ItemService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "ItemSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "ItemSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "ItemSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef' OR UpdateType = 'ControlledInventoryItemCodeRef'")
})
public class ItemSyncMDB extends DataReferenceMDB {

    @Inject
    ItemService itemService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = itemService;
    }
}
