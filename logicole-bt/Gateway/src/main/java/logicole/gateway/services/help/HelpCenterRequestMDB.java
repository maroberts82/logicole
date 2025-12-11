package logicole.gateway.services.help;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.help.HelpCenterRequest;
import logicole.common.general.util.JSONUtil;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;

@MessageDriven(name = "HelpCenterRequestMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/HelpCenterRequest"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")})
public class HelpCenterRequestMDB extends BaseMDB {

    @Inject
    private HelpService helpService;

    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {
        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            HelpCenterRequest hcRequest = jsonUtil.deserialize(messageText, HelpCenterRequest.class);
            helpService.processHelpCenterRequest(hcRequest);
        } catch (IOException | JMSException ex) {
            this.logger.error("Error processing Help Center Request request ", ex.getMessage());
        }
    }
}
