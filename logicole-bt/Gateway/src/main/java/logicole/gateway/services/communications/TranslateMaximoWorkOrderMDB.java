package logicole.gateway.services.communications;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.communications.maximo.MaximoWorkOrderInboundWrapper;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.Destination;
import java.io.IOException;

@MessageDriven(name = "TranslateMaximoWorkOrderMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/MaximoWorkOrder_Request"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})
public class TranslateMaximoWorkOrderMDB extends DataReferenceMDB {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsTranslationService communicationsTranslationService;

    @Override
    protected void processBusinessEvent(BusinessEvent businessEvent, Destination jmsReplyTo) {
        logger.info("!!!!!! Getting data from MaximoWorkOrder_Request queue.");

        try {
            MaximoWorkOrderInboundWrapper maximoWorkOrderWrapper = jsonUtil.deserialize(
                businessEvent.parameterJson, MaximoWorkOrderInboundWrapper.class);
            communicationsTranslationService.translateMaximoWorkOrder(maximoWorkOrderWrapper);
        } catch (IOException | ApplicationException ex) {
            logger.error("ERROR: Processing Maximo Work Order Request: " + ex.getMessage());
        }
    }
}
