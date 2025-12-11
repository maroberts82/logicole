package logicole.gateway.services.realpropertyproject.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realpropertyproject.RequirementService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "RequirementSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "RequirementSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "RequirementSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'CustomFieldRef' " +
                        "OR UpdateType = 'FacilityRef' " +
                        "OR UpdateType = 'FundingNodeRef' " +
                        "OR UpdateType = 'FundingSourceRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'SiteRef' " +
                        "OR UpdateType = 'SpaceRef' " +
                        "OR UpdateType = 'TagRef'"
        )
})
public class RequirementSyncMDB extends DataReferenceMDB<RequirementService> {

    @Inject
    RequirementService requirementService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = requirementService;
    }
}
