package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsXmlValidationMicroserviceApi;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsXmlValidationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CommunicationsXmlValidationMicroservice extends Microservice
    implements ICommunicationsXmlValidationMicroserviceApi {

    @Inject
    private CommunicationsXmlValidationManager communicationsXmlValidationManager;

    public CommunicationsXmlValidationMicroservice() {
        super("Communications Xml Validation");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = communicationsXmlValidationManager;
    }

    @Override
    public String validateMaximoWorkOrder(MaximoDocument workOrder) {
        return communicationsXmlValidationManager.validateMaximoWorkOrder(workOrder);
    }
}
