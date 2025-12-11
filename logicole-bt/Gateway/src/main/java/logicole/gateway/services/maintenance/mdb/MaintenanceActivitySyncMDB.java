package logicole.gateway.services.maintenance.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.maintenance.MaintenanceActivityService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "MaintenanceActivitySyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "MaintenanceActivitySyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "MaintenanceActivitySyncMDB"),
        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrganizationRef' "
        )
})
public class MaintenanceActivitySyncMDB extends DataReferenceMDB<MaintenanceActivityService> {
    @Inject
    MaintenanceActivityService maintenanceActivityService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = maintenanceActivityService;
    }
}
