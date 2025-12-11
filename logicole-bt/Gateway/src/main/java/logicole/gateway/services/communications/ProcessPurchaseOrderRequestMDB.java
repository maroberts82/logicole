package logicole.gateway.services.communications;


import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.DataReferenceMDB;

import java.io.IOException;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.Destination;

@MessageDriven(name = "ProcessPurchaseOrderRequestMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/PurchaseOrderTransmit_Request"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})
public class ProcessPurchaseOrderRequestMDB extends DataReferenceMDB {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsTransmitService communicationsTransmitService;
    @Override
    protected void processBusinessEvent(BusinessEvent businessEvent, Destination jmsReplyTo) {
        logger.info("!!!!!! Getting data from PurchaseOrderTransmit_Request queue.");

        try {
            PurchaseOrderSubmitRequest purchaseOrderSubmitRequest = jsonUtil.deserialize(
                businessEvent.parameterJson,
                PurchaseOrderSubmitRequest.class);
            communicationsTransmitService.transmitPurchaseOrder(purchaseOrderSubmitRequest);
        } catch (IOException ex) {
            logger.error("ERROR: Processing Purchase Order Request: " + ex.getMessage());
        }
    }
}
