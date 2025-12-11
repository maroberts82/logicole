package logicole.gateway.services.spacemanagement.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.spacemanagement.SpaceLookupService;
import logicole.gateway.services.spacemanagement.SpaceLookupService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "SpaceLookupSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "SpaceLookupSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "SpaceLookupSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class SpaceLookupSyncMDB extends DataReferenceMDB<SpaceLookupService> {

    @Inject
    private SpaceLookupService spaceLookupService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = spaceLookupService;
    }
}
