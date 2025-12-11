package logicole.gateway.services.spacemanagement.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.spacemanagement.SpaceManagementService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "SpaceManagementSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "SpaceManagementSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "SpaceManagementSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'CustomFieldRef' " +
                        "OR UpdateType = 'FacilityRef' " +
                        "OR UpdateType = 'OccupantRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'SiteRef' " +
                        "OR UpdateType = 'TagRef' " +
                        "OR UpdateType = 'ZoneTypeRef' " +
                        "OR UpdateType = 'DmisIdRef'"
        )
})
public class SpaceManagementSyncMDB extends DataReferenceMDB<SpaceManagementService> {

    @Inject
    private SpaceManagementService spaceManagementService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = spaceManagementService;
    }
}
