package logicole.gateway.services.maintenance.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.maintenance.TechnicianService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "TechnicianSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "TechnicianSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "TechnicianSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'UserProfileRef' " +
                        "OR UpdateType = 'JobClassRef' " +
                        "OR UpdateType = 'MaintenanceTeamRef' "
        )
})
public class TechnicianSyncMDB extends DataReferenceMDB<TechnicianService> {
    @Inject
    TechnicianService technicianService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = technicianService;
    }
}
