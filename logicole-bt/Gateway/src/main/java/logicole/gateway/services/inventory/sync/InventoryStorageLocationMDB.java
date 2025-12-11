package logicole.gateway.services.inventory.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.inventory.LocationService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "InventoryStorageLocationMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "InventoryStorageLocationMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "InventoryStorageLocationMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'InventorySystemRef'" +
                "OR UpdateType = 'LocationTypeRef'"
        )
})
public class InventoryStorageLocationMDB extends DataReferenceMDB {

    @Inject
    LocationService locationService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = locationService;
    }

}
