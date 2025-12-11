package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.realproperty.FacilityService;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;

@MessageDriven(name = "RealPropertyDataSyncResponseQueueMDB", activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/RealPropertyDataSync_Response"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")})

public class RealPropertyDataSyncResponseQueueMDB extends BaseMDB {

    @Inject
    private FacilityService facilityService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {
         JSONUtil ju = new JSONUtil();
        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            RealPropertyDataSyncResponse response = ju.deserialize(messageText, RealPropertyDataSyncResponse .class);

            facilityService.processRealPropertyDataSyncResponse(response);

        } catch (IOException | JMSException | ApplicationException ex) {
            this.logger.error("ERROR: processing Site Catalog record ", ex.getMessage());
        }
    }
}

// This needs to go in standalone-full.xml <subsystem xmlns="urn:jboss:domain:messaging-activemq:1.0"> section:
// <jms-queue name="ABiSiteCatalogRequestBroker" entries="queue/ABiSiteCatalogRequestBroker java:jboss/exported/jms/queue/ABiSiteCatalogRequestBroker"/>
