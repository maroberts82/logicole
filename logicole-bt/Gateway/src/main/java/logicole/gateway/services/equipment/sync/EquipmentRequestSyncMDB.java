package logicole.gateway.services.equipment.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.equipment.EquipmentRequestService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "EquipmentRequestSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "EquipmentRequestSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "EquipmentRequestSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'WorkflowProcessingRef' " +
                        "OR UpdateType = 'MinimumEssentialCharacteristicsRef' " +
                        "OR UpdateType = 'ModalityRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'WorkflowDefinitionRef' "
        )
})
public class EquipmentRequestSyncMDB extends DataReferenceMDB<EquipmentRequestService> {

    @Inject
    private MecEquipmentRequestSyncProcessor mecEquipmentRequestSyncProcessor;

    @Inject
    private EquipmentRequestService equipmentRequestService;

    @PostConstruct
    protected void setupProcessors() {
        this.gatewayService = equipmentRequestService;

        this.syncManager.addProcessor(EReferences.MEC.toString(), mecEquipmentRequestSyncProcessor);
    }
}
