package logicole.gateway.services.organization.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.organization.OrganizationService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "OrganizationSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "OrganizationSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "OrganizationSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'RoleRef' " +
                        "OR UpdateType = 'OrganizationRef'" +
                        "OR UpdateType = 'OrganizationTypeRef' "
        )
})
public class OrganizationSyncMDB extends DataReferenceMDB<OrganizationService> {
    @Inject
    OrganizationSyncProcessor organizationSyncProcessor;

    @Inject
    OrganizationService organizationService;

    @PostConstruct
    protected void setupProcessors() {
        this.gatewayService = organizationService;

        this.syncManager.addProcessor(EReferences.ORGANIZATION.toString(), organizationSyncProcessor);
    }
}
