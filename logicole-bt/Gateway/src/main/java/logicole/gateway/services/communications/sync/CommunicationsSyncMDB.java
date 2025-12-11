package logicole.gateway.services.communications.sync;

import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.common.DataReferenceMDB;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "CommunicationsSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "CommunicationsSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "CommunicationsSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'DmlssHostRef' "
                + "OR UpdateType = 'OrganizationRef'"
                + "OR UpdateType = 'SellerRef'")
})
public class CommunicationsSyncMDB extends DataReferenceMDB {

    @Inject
    private CommunicationsDmlssHostSyncProcessor communicationsDmlssHostSyncProcessor;
    @Inject
    private CommunicationsOrganizationSyncProcessor eglnOrganizationSyncProcessor;
    @Inject
    private CommunicationsSellerSyncProcessor communicationsSellerSyncProcessor;

    @PostConstruct
    protected void setupProcessors() {
        this.syncManager.addProcessor(EReferences.DMLSS_HOST.toString(), communicationsDmlssHostSyncProcessor);
        this.syncManager.addProcessor(EReferences.ORGANIZATION.toString(), eglnOrganizationSyncProcessor);
        this.syncManager.addProcessor(EReferences.SALE_SELLER.toString(), communicationsSellerSyncProcessor);
    }
}
