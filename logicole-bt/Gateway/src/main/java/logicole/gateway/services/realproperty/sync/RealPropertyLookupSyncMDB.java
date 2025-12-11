package logicole.gateway.services.realproperty.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realproperty.RealPropertyLookupService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "RealPropertyLookupSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "RealPropertyLookupSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "RealPropertyLookupSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class RealPropertyLookupSyncMDB extends DataReferenceMDB<RealPropertyLookupService> {

    @Inject
    RealPropertyLookupService realPropertyLookupService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = realPropertyLookupService;
    }
}
