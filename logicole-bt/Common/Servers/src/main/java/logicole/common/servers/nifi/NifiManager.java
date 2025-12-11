package logicole.common.servers.nifi;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.jms.JmsClient;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class NifiManager extends BaseManager {

    @Inject
    JmsClient jmsClient;
    @Inject
    ConfigurationManager configurationManager;
    private String equipmentRequestRequestQueue = "EquipmentRequest_Request";
    private String equipmentRecordRequestQueue = "EquipmentRecord_Request";
    private String nifiBaseUrl;

    public void sendEquipmentRequestToDmlss(String request) {
        jmsClient.sendTextMessageToQueue(request, equipmentRequestRequestQueue, JmsClient.BUSINESS_EVENT, null);
    }

    public void getEquipmentRecordFromDmlss(String request) {
        jmsClient.sendTextMessageToQueue(request, equipmentRecordRequestQueue, null, null);
    }

}
