package logicole.gateway.services.realpropertysection.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.realpropertysection.SectionLookupService;
import logicole.gateway.services.realpropertysection.SectionService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "SectionLookupMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "SectionLookupMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "SectionLookupMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class SectionLookupMDB extends DataReferenceMDB<SectionLookupService> {

    @Inject
    SectionLookupService sectionLookupService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = sectionLookupService;
    }
}
