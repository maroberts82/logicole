package logicole.gateway.services.realpropertyproject.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realpropertyproject.ProjectService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "ProjectSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "ProjectSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "ProjectSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'AssetRef' " +
                        "OR UpdateType = 'CustomFieldRef' " +
                        "OR UpdateType = 'FacilityRef' " +
                        "OR UpdateType = 'FundingNodeRef' " +
                        "OR UpdateType = 'FundingSourceRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'RealPropertyProjectRef' " +
                        "OR UpdateType = 'SiteRef' " +
                        "OR UpdateType = 'SpaceRef' " +
                        "OR UpdateType = 'TagRef' " +
                        "OR UpdateType = 'ZoneRef'"
        )
})
public class ProjectSyncMDB extends DataReferenceMDB<ProjectService> {

    @Inject
    ProjectService projectService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = projectService;
    }
}
