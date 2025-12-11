package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.asset.AssetScheduleService;
import logicole.gateway.services.asset.sync.ScheduleAssetSyncProcessor;
import logicole.gateway.services.asset.sync.ScheduleMaintenanceProcedureSyncProcessor;
import logicole.gateway.services.asset.sync.ScheduleSpaceSynProcessor;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "ScheduleSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "ScheduleSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "ScheduleSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'MaintenanceProcedureRef' " +
                        "OR UpdateType = 'AssetRef' " +
                        "OR UpdateType = 'SpaceRef' " +
                        "OR UpdateType = 'OrganizationRef'")

})
public class ScheduleSyncMDB extends DataReferenceMDB<AssetScheduleService> {

    @Inject
    private ScheduleMaintenanceProcedureSyncProcessor scheduleMaintenanceProcedureSyncProcessor;
    @Inject
    private ScheduleAssetSyncProcessor scheduleAssetSyncProcessor;
    @Inject
    private ScheduleSpaceSynProcessor scheduleSpaceSynProcessor;
    @Inject
    private AssetScheduleService assetScheduleService;


    @PostConstruct
    protected void setupProcessors() {
        this.gatewayService = assetScheduleService;

        this.syncManager.addProcessor(EReferences.ASSET_MAINTENANCE_PROCEDURE_REF.toString(), scheduleMaintenanceProcedureSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_REF.toString(), scheduleAssetSyncProcessor);
        this.syncManager.addProcessor(EReferences.SPACE.toString(), scheduleSpaceSynProcessor);
    }

}
