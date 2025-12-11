package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.asset.sync.*;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "BusinessContactSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "BusinessContactSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "BusinessContactSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef' ")
})
public class BusinessContactSyncMDB extends DataReferenceMDB {
    @Inject
    private BusinessContactOrganizationSyncProcessor businessContactOrganizationSyncProcessor;

    @PostConstruct
    protected void setupProcessors(){
        this.syncManager.addProcessor(EReferences.ORGANIZATION.toString(), businessContactOrganizationSyncProcessor);
    }
}
