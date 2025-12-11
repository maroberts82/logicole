package logicole.gateway.services.equipment.messagedriven;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.abi.AbiStagingService;
import logicole.gateway.services.equipment.EquipmentRecordService;

import java.io.IOException;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.*;

@MessageDriven(name = "EquipmentRecordResponseMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/EquipmentRecord_Response"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "EquipmentRecordSub"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "EquipmentRecordClient")})
public class EquipmentRecordResponseMDB extends BaseMDB {

    @Inject
    private EquipmentRecordService equipmentRecordService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {

        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            EquipmentRecord record = jsonUtil.deserialize(messageText, EquipmentRecord.class);

            equipmentRecordService.processEquipmentRecordMessage(record);

        } catch (IOException | JMSException ex) {
            this.logger.error("ERROR: processing Equipment Record Response. Error: {}", ex.getMessage());
        }
    }

}
