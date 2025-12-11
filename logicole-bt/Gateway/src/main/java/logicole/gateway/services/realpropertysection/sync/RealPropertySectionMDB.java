package logicole.gateway.services.realpropertysection.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realpropertysection.SectionService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "RealPropertySectionMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "RealPropertySectionMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "RealPropertySectionMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'CustomFieldRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'FacilityRef' " +
                        "OR UpdateType = 'TagRef' "
        )
})
public class RealPropertySectionMDB extends DataReferenceMDB<SectionService> {

    @Inject
    SectionService sectionService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = sectionService;
    }
}
