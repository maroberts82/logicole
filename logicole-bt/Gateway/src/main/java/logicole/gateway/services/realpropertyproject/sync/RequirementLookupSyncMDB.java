package logicole.gateway.services.realpropertyproject.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realpropertyproject.RequirementLookupService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "RequirementLookupSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "RequirementLookupSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "RequirementLookupSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class RequirementLookupSyncMDB extends DataReferenceMDB<RequirementLookupService> {

    @Inject
    RequirementLookupService requirementLookupService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = requirementLookupService;
    }
}
