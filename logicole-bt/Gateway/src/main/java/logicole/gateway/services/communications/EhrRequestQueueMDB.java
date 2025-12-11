package logicole.gateway.services.communications;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;

import java.io.IOException;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.Destination;

@MessageDriven(name = "EhrRequestQueueMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/EhrRequestBroker"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})

public class EhrRequestQueueMDB extends DataReferenceMDB {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrRequestQueueService ehrRequestQueueService;

    @Override
    protected void processBusinessEvent(BusinessEvent businessEvent, Destination jmsReplyTo) {
        try {
            EhrRequest ehrRequest = jsonUtil.deserialize(businessEvent.parameterJson, EhrRequest.class);
            ehrRequestQueueService.processEhrRequest(ehrRequest);
        } catch (IOException ex) {
            this.logger.error("An error occurred while processing EHR Business Event: " + ex.getMessage());
        } catch (ApplicationException e) {
            this.logger.error("An ApplicationException occurred while processing EHR Business Event: " + e.getMessage());
        }
    }
}
