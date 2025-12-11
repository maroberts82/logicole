package logicole.gateway.services.realpropertyproject.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realpropertyproject.ProjectLookupService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "ProjectLookupSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "ProjectLookupSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "ProjectLookupSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class ProjectLookupSyncMDB extends DataReferenceMDB<ProjectLookupService> {

    @Inject
    ProjectLookupService projectLookupService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = projectLookupService;
    }
}
