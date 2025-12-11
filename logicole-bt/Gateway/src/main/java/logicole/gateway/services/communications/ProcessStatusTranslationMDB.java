package logicole.gateway.services.communications;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceSystemType;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;

@MessageDriven(name = "ProcessEdiTranslationMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/EdiIngestTranslationBroker"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})
public class ProcessStatusTranslationMDB extends BaseMDB {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsTranslationService communicationsTranslationService;

    @Override
    protected void processMessage(Message message) {
        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            String messageId = message.getJMSMessageID().replace("ID:", "");
            X12TranslationWrapper x12TranslationWrapper = jsonUtil.deserialize(messageText, X12TranslationWrapper.class);
            x12TranslationWrapper.messageId = messageId;

            final String interfaceSystem =
                    StringUtil.safeToUppercase(x12TranslationWrapper.httpIncomingWrapper.interfaceSystem.toString());

            if (StringUtil.safeEqualsIgnoreCase(interfaceSystem, EInterfaceSystemType.EDI.toString())) {
                communicationsTranslationService.translateInboundEdiTransactions(x12TranslationWrapper);
            } else if (StringUtil.safeEqualsIgnoreCase(interfaceSystem, EInterfaceSystemType.ECAT.toString())
                    || (StringUtil.safeEqualsIgnoreCase(interfaceSystem, EInterfaceSystemType.REACHBACK.toString()))) {
                XmlOrderStatusTranslationWrapper xmlWrapper =
                        jsonUtil.deserialize(messageText, XmlOrderStatusTranslationWrapper.class);
                xmlWrapper.messageId = messageId;
                communicationsTranslationService.translateInboundXmlOrderStatusTransactions(xmlWrapper);
            }
        } catch (IOException | JMSException ex) {
            logger.error("ERROR: Processing EDI translation request: " + ex.getMessage());
        }
    }
}
