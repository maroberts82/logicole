package logicole.gateway.services.workorder.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequest;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.Destination;
import java.io.IOException;

@MessageDriven(name = "MaximoWorkOrderMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/MaximoWorkRequest_Response"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})
public class MaximoWorkOrderMDB extends DataReferenceMDB {

    @Inject
    private JSONUtil jsonUtil;

    @Inject
    WorkOrderService workOrderService;

    @Override
    protected void processBusinessEvent(BusinessEvent businessEvent, Destination jmsReplyTo) {
        try {
            CommunicationsMaximoResponse communicationsMaximoResponse = jsonUtil.deserialize(businessEvent.parameterJson, CommunicationsMaximoResponse.class);
            if ( !StringUtil.isEmptyOrNull(communicationsMaximoResponse.transmissionStatus)  && !StringUtil.isEmptyOrNull(communicationsMaximoResponse.transmissionStatusDetails)) {
            	workOrderService.setMaximoWorkTransmissionStatus(communicationsMaximoResponse);
            }
            else {
	            MaximoWorkRequest maximoWorkRequest = communicationsMaximoResponse.maximoWorkRequest;
	            if (maximoWorkRequest != null) {
	                workOrderService.processMaximoWorkRequest(maximoWorkRequest);
	            }
            }
        } catch (IOException | ApplicationException ex) {
            logger.error("ERROR: Processing Maximo Work Request Response: " + ex.getMessage());
        }
    }
}
