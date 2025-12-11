package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.asset.MedicalEquipmentService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "MedicalEquipmentSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "MedicalEquipmentSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "MedicalEquipmentSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'CustodianRef' " +
                "OR UpdateType = 'OrganizationRef' "+ 
				"OR UpdateType = 'ItemRef' " +
                "OR UpdateType = 'UserProfileRef'"
		)
})
public class MedicalEquipmentSyncMDB extends DataReferenceMDB<MedicalEquipmentService> {
    @Inject
    private MedicalEquipmentService medicalEquipmentService;

    @PostConstruct
    protected void setupProcessors() {
        this.gatewayService = medicalEquipmentService;
    }
}
