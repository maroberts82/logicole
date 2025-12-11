package logicole.gateway.services.assemblage.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.assemblage.AssemblageService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "AssemblageSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AssemblageSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AssemblageSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                        "UpdateType = 'AssemblageItemRef' " +
                        "OR UpdateType = 'AssemblageRef' " +
                        "OR UpdateType = 'OrganizationRef'"
        )
})
public class AssemblageSyncMDB extends DataReferenceMDB<AssemblageService> {

    @Inject
    private AssemblageService assemblageService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = assemblageService;
    }
}
