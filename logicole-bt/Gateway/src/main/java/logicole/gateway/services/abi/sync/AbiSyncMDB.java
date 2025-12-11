package logicole.gateway.services.abi.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "AbiSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AbiSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AbiSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'CriticalItemCategoryRef'")
})

public class AbiSyncMDB extends DataReferenceMDB {

    @Inject
    private AbiCriticalItemCategorySyncProcessor abiCriticalItemCategorySyncProcessor;

    @PostConstruct
    protected void setupProcessors() {
        this.syncManager.addProcessor(EReferences.CRITICAL_ITEM_CATEGORY.toString(), abiCriticalItemCategorySyncProcessor);
    }
}
