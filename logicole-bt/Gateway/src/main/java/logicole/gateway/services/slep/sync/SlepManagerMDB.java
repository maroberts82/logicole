package logicole.gateway.services.slep.sync;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;

@MessageDriven(name = "SlepManagerMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "SlepManagerMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "SlepManagerMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'SlepCatalogRef'")
})
public class SlepManagerMDB extends DataReferenceMDB {

    @Inject
    private CatalogSyncProcessor catalogSyncProcessor;
    
    @PostConstruct
    protected void setupProcessors() {
        this.syncManager.addProcessor(EReferences.SLEP_CATALOG.toString(), catalogSyncProcessor);
    }
}
