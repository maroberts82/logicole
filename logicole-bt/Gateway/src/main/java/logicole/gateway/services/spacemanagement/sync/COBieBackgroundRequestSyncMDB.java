package logicole.gateway.services.spacemanagement.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.spacemanagement.cobie.COBieBackgroundRequestService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "COBieBackgroundRequestSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "COBieBackgroundRequestSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "COBieBackgroundRequestSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class COBieBackgroundRequestSyncMDB extends DataReferenceMDB<COBieBackgroundRequestService> {

    @Inject
    COBieBackgroundRequestService cOBieBackgroundRequestService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = cOBieBackgroundRequestService;
    }
}
