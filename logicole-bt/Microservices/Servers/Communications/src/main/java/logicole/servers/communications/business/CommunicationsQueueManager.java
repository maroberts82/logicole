package logicole.servers.communications.business;

import logicole.common.general.jms.JmsClient;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CommunicationsQueueManager extends BaseManager {

    public static final String RP_DATA_SYNC_RESPONSE_QUEUE = "RealPropertyDataSync_Response";
    public static final String MAXIMO_WORK_REQUEST_RESPONSE_QUEUE = "MaximoWorkRequest_Response";
    public static final String EHR_REQUEST_BROKER_QUEUE = "EhrRequestBroker";
    public static final String MAXIMO_WORK_ORDER_REQUEST_QUEUE = "MaximoWorkOrder_Request";
    public static final String GFEBS_INBOUND_TRANSLATION_BROKER = "GfebsInboundTranslationBroker";
    public static final String PROCESS_GFEBS_INBOUND_BROKER = "ProcessGfebsInboundBroker";
    public static final String EDI_INGEST_TRANSLATION_BROKER = "EdiIngestTranslationBroker";
    public static final String PURCHASING_INGEST_PROCESSOR_BROKER = "PurchasingIngestProcessorBroker";
    public static final String INVENTORY_INGEST_PROCESSOR_BROKER = "InventoryIngestProcessorBroker";

    @Inject
    private JmsClient jmsClient;

    public void addResponseToQueue(String response, String queueName) {
        logger.debug(String.format("Adding response to %s queue: %s", queueName,  response));
        jmsClient.sendTextMessageToQueue(response, queueName, JmsClient.BUSINESS_EVENT, null);
    }
}
