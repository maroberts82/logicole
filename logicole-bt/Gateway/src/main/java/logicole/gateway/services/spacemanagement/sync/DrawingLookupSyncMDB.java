package logicole.gateway.services.spacemanagement.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.spacemanagement.DrawingLookupService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "DrawingLookupSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "DrawingLookupSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "DrawingLookupSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class DrawingLookupSyncMDB extends DataReferenceMDB<DrawingLookupService> {

    @Inject
    private DrawingLookupService drawingLookupService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = drawingLookupService;
    }
}
