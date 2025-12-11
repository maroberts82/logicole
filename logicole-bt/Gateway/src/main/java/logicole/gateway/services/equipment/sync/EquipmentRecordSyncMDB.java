package logicole.gateway.services.equipment.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "EquipmentRecordSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "EquipmentRecordSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "EquipmentRecordSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'ABiCatalogRecordRef'")
})
public class EquipmentRecordSyncMDB extends DataReferenceMDB {

    @Inject
    private EquipmentRecordAbiCatalogSyncProcessor equipmentRecordAbiCatalogSyncProcessor;

    @PostConstruct
    protected void setupProcessors() {
        this.syncManager.addProcessor(EReferences.ABI_CATALOG_RECORD.toString(), equipmentRecordAbiCatalogSyncProcessor);
    }

}
