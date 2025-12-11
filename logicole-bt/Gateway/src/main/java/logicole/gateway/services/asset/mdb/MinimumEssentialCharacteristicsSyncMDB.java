package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.asset.MinimumEssentialCharacteristicsService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "MinimumEssentialCharacteristicsSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "MinimumEssentialCharacteristicsSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "MinimumEssentialCharacteristicsSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'OrganizationRef'")
})
public class MinimumEssentialCharacteristicsSyncMDB extends DataReferenceMDB<MinimumEssentialCharacteristicsService> {

    @Inject
    MinimumEssentialCharacteristicsService minimumEssentialCharacteristicsService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = minimumEssentialCharacteristicsService;
    }
}
