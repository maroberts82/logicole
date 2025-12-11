package logicole.gateway.services.communications;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;

import java.io.IOException;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.Destination;

@MessageDriven(name = "ProcessMaximoWorkRequestForTransmitMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/MaximoWorkRequest_Request"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})
public class ProcessMaximoWorkRequestForTransmitMDB extends DataReferenceMDB {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsTransmitService communicationsTransmitService;

    @Override
    protected void processBusinessEvent(BusinessEvent businessEvent, Destination jmsReplyTo) {
        logger.info("!!!!!! Getting data from MaximoWorkRequest_Request queue.");

        try {
            CommunicationsMaximoResponse maximoResponse = jsonUtil.deserialize(
                businessEvent.parameterJson,
                CommunicationsMaximoResponse.class);
            communicationsTransmitService.transmitMaximoTransaction(maximoResponse);
        } catch (IOException | ApplicationException ex) {
            logger.error("ERROR: Processing Maximo Work Request Request: " + ex.getMessage());
        }
    }
}
