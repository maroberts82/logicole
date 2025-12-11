package logicole.gateway.services.maintenance.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.maintenance.MaintenanceProcedureService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "MaintenanceProcedureSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "MaintenanceProcedureSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "MaintenanceProcedureSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'CatalogRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'GenericPartRef' " +
                        "OR UpdateType = 'TestEquipmentSpecialToolRef' " +
                        "OR UpdateType = 'NomenclatureRef' " +
                        "OR UpdateType = 'MiscellaneousSupplyRef' "),
})
public class MaintenanceProcedureSyncMDB extends DataReferenceMDB<MaintenanceProcedureService> {
    @Inject
    MaintenanceProcedureService maintenanceProcedureService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = maintenanceProcedureService;
    }
}
