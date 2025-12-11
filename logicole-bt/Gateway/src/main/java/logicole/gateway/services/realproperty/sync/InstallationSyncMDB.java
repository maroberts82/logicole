package logicole.gateway.services.realproperty.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realproperty.InstallationService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "InstallationSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "InstallationSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "InstallationSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'InstallationRef' " +
                "OR UpdateType = 'OrganizationRef'"
        )
})
public class InstallationSyncMDB extends DataReferenceMDB<InstallationService> {

    @Inject
    InstallationService installationService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = installationService;
    }
}
