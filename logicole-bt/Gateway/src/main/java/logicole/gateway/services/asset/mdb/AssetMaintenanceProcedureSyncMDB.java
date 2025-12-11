package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "AssetMaintenanceProcedureSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AssetMaintenanceProcedureSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AssetMaintenanceProcedureSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class AssetMaintenanceProcedureSyncMDB extends DataReferenceMDB<AssetMaintenanceProcedureService> {

    @Inject
    AssetMaintenanceProcedureService assetMaintenanceProcedureService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = assetMaintenanceProcedureService;
    }
}
