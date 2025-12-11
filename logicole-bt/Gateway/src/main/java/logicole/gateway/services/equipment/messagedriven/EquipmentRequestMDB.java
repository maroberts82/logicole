package logicole.gateway.services.equipment.messagedriven;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.equipment.request.EquipmentRequestResponse;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.equipment.EquipmentRequestService;

import java.io.IOException;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;

@MessageDriven(name = "EquipmentRequestResponseMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/EquipmentRequest_Response"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
    @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "EquipmentRequestSub"),
    @ActivationConfigProperty(propertyName = "clientId", propertyValue = "EquipmentRequestClient")})
public class EquipmentRequestMDB extends BaseMDB {

    @Inject
    private EquipmentRequestService equipmentRequestService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {

        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            EquipmentRequestResponse requestResponse = jsonUtil.deserialize(messageText, EquipmentRequestResponse.class);

            equipmentRequestService.processEquipmentRequestResponse(requestResponse);

        } catch (IOException | JMSException ex) {
            this.logger.error("ERROR: processing Equipment Request Response ", ex.getMessage());
        }
    }
}
