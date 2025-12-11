package logicole.gateway.services.workorder.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.workorder.MedicalEquipmentWorkOrderService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "MedicalEquipmentWorkOrderSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "MedicalEquipmentWorkOrderSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "MedicalEquipmentWorkOrderSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "UpdateType = 'CustodianRef'")
})
public class MedicalEquipmentWorkOrderSyncMDB extends DataReferenceMDB<MedicalEquipmentWorkOrderService> {

    @Inject
    MedicalEquipmentWorkOrderService medicalEquipmentWorkOrderService;

    @PostConstruct
    protected void postConstruct() {
        this.gatewayService = medicalEquipmentWorkOrderService;
    }
}
