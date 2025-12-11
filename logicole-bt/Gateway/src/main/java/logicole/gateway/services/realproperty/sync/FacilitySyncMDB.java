package logicole.gateway.services.realproperty.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realproperty.FacilityService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "FacilitySyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "FacilitySyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "FacilitySyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'FacilityRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'SiteRef' " +
                        "OR UpdateType = 'DmisIdRef'"
        )
})
public class FacilitySyncMDB extends DataReferenceMDB<FacilityService> {
    @Inject
    FacilityService facilityService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = facilityService;
    }
}
