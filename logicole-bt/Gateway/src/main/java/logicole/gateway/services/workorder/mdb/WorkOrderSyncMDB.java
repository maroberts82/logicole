package logicole.gateway.services.workorder.mdb;

import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.workorder.WorkOrderService;
import logicole.gateway.services.workorder.sync.ImpactReasonSyncProcessor;
import logicole.gateway.services.workorder.sync.ImpactTypeSyncProcessor;
import logicole.gateway.services.workorder.sync.WorkOrderAssetSyncProcessor;
import logicole.gateway.services.workorder.sync.WorkOrderCustomFieldSyncProcessor;
import logicole.gateway.services.workorder.sync.WorkOrderScheduleSyncProcessor;
import logicole.gateway.services.workorder.sync.WorkOrderSpaceSyncProcessor;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "WorkOrderSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "WorkOrderSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "WorkOrderSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'ImpactTypeRef' " +
                        "OR UpdateType = 'ImpactReasonRef' " +
                        "OR UpdateType = 'AssetRef' " +
                        "OR UpdateType = 'ScheduleRef' " +
                        "OR UpdateType = 'CustomFieldRef' " +
                        "OR UpdateType = 'SpaceRef' " +
                        "OR UpdateType = 'InstallationRef' " +
                        "OR UpdateType = 'OrganizationRef'"
        )
})
public class WorkOrderSyncMDB extends DataReferenceMDB<WorkOrderService> {

    @Inject
    WorkOrderService workOrderService;
    @Inject
    private ImpactTypeSyncProcessor impactTypeSyncProcessor;
    @Inject
    private ImpactReasonSyncProcessor impactReasonSyncProcessor;
    @Inject
    private WorkOrderAssetSyncProcessor workOrderAssetSyncProcessor;
    @Inject
    private WorkOrderScheduleSyncProcessor workOrderScheduleSyncProcessor;
    @Inject
    private WorkOrderCustomFieldSyncProcessor workOrderCustomFieldSyncProcessor;
    @Inject
    private WorkOrderSpaceSyncProcessor workOrderSpaceSyncProcessor;

    @PostConstruct
    protected void setupProcessors() {
        this.syncManager.addProcessor(EReferences.WORK_ORDER_IMPACT_TYPE_REF.toString(), impactTypeSyncProcessor);
        this.syncManager.addProcessor(EReferences.WORK_ORDER_IMPACT_REASON_REF.toString(), impactReasonSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_REF.toString(), workOrderAssetSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_SCHEDULE_REF.toString(), workOrderScheduleSyncProcessor);
        this.syncManager.addProcessor(EReferences.CUSTOM_FIELD.toString(), workOrderCustomFieldSyncProcessor);
        this.syncManager.addProcessor(EReferences.SPACE.toString(), workOrderSpaceSyncProcessor);
    }

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = workOrderService;
    }
}
