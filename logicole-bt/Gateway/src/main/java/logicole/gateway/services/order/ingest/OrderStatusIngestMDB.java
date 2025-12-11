package logicole.gateway.services.order.ingest;

import logicole.common.crossservice.mdb.BaseMDB;
import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.order.order.PurchasingStatus;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.order.OrderService;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;
import java.util.List;

@MessageDriven(name = "OrderStatusIngestMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/PurchasingIngestProcessorBroker"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
public class OrderStatusIngestMDB extends BaseMDB {
    @Inject
    private OrderService orderService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {
        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            PurchasingStatusWrapper purchasingStatusWrapper = jsonUtil.deserialize(messageText, PurchasingStatusWrapper.class);
            orderService.ingestOrderItemStatus(purchasingStatusWrapper);
        } catch (IOException | JMSException ex) {
            logger.error("ERROR: Processing Order Status EDI ingest request");
        }
    }
}

// This needs to be in standalone-full.xml <subsystem xmlns="urn:jboss:domain:messaging-activemq:1.0"> section:
// <jms-queue name="PurchasingIngestProcessorBroker" entries="java:jboss/exported/jms/queue/PurchasingIngestProcessorBroker"/>

