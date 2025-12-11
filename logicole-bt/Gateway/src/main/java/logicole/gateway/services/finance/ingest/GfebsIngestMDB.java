package logicole.gateway.services.finance.ingest;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.communications.finance.gfebs.GfebsIngestWrapper;
import logicole.common.general.util.JSONUtil;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;

@MessageDriven(name = "GfebsIngestMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/ProcessGfebsInboundBroker"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
public class GfebsIngestMDB extends BaseMDB {
    @Inject
    FinanceIngestService financeIngestService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                TextMessage textMessage = (TextMessage) message;
                String messageText = textMessage.getText();
                GfebsIngestWrapper gfebsIngestWrapper = jsonUtil.deserialize(messageText, GfebsIngestWrapper.class);
                financeIngestService.ingest(gfebsIngestWrapper);
            } else {
                //TODO: notify
            }
        } catch (IOException | JMSException ex) {
            logger.error("ERROR: Processing GFEBS XML ingest request: " + ex.getMessage());
        }
    }
}
