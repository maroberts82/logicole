package logicole.gateway.services.communications;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.util.JSONUtil;

import java.io.IOException;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.Destination;

@MessageDriven(name = "ProcessRealPropertyDataSyncRequestMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/RealPropertyDataSync_Request"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
})

public class ProcessRealPropertyDataSyncRequestMDB extends DataReferenceMDB {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsTransmitService communicationsTransmitService;

    @Override
    protected void processBusinessEvent(BusinessEvent businessEvent, Destination jmsReplyTo) {
        logger.info("!!!!!! Getting data from RealPropertyDataSync_Request queue.");

        try {
            RealPropertySyncWrapper realPropertySyncWrapper = jsonUtil.deserialize(
                    businessEvent.parameterJson,
                    RealPropertySyncWrapper.class);
            communicationsTransmitService.syncRealPropertyData(realPropertySyncWrapper);
        } catch (IOException ex) {
            logger.error("ERROR: Processing Real Property Data Sync Request: " + ex.getMessage());
        }
    }
}
