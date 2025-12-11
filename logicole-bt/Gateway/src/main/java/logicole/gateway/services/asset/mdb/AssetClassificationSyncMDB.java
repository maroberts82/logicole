package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.asset.AssetClassificationService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "AssetClassificationSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AssetClassificationSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AssetClassificationSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrganizationRef' " +
                "OR UpdateType = 'UserProfileRef'"
        )
})
public class AssetClassificationSyncMDB extends DataReferenceMDB<AssetClassificationService> {

    @Inject
    AssetClassificationService assetClassificationService;

    @PostConstruct
    private void postConstruct() {
        this.gatewayService = assetClassificationService;
    }
}
