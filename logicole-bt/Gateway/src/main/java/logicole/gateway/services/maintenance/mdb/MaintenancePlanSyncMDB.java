package logicole.gateway.services.maintenance.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.maintenance.MaintenancePlanService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "MaintenancePlanSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "MaintenancePlanSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "MaintenancePlanSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'NomenclatureRef' " +
                        "OR UpdateType = 'AssetRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'ItemRef' " +
                        "OR UpdateType = 'UserProfileRef'"
        )
})
public class MaintenancePlanSyncMDB extends DataReferenceMDB<MaintenancePlanService> {
    @Inject
    MaintenancePlanService maintenancePlanService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = maintenancePlanService;
    }
}
