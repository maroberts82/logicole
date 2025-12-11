package logicole.gateway.services.communications;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.general.util.JSONUtil;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;

@MessageDriven(name = "ProcessGfebsInboundTranslationBrokerMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/GfebsInboundTranslationBroker"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})
public class ProcessGfebsInboundTranslationBrokerMDB extends BaseMDB {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsTranslationService communicationsTranslationService;

    @Override
    protected void processMessage(Message message) {
        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            GfebsTranslationWrapper gfebsDataWrapper = jsonUtil.deserialize(messageText, GfebsTranslationWrapper.class);
            gfebsDataWrapper.messageId = message.getJMSMessageID().replace("ID:", "");
            communicationsTranslationService.translateInboundGfebsTransactions(gfebsDataWrapper);

            logger.info(String.format("GFEBS XML data to process: %s", gfebsDataWrapper.httpIncomingWrapper.payload));
            logger.info(String.format("User processing the GFEBS data: %s", gfebsDataWrapper.currentUserBtRef.fullName));
            logger.info(String.format("Message ID: %s", gfebsDataWrapper.messageId));
        } catch (IOException | JMSException ex) {
            logger.error("ERROR: Processing GFEBS XML translation request: " + ex.getMessage());
        }
    }

}