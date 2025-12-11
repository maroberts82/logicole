package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsXmlValidationMicroserviceApi;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CommunicationsXmlValidationService extends BaseGatewayService<ICommunicationsXmlValidationMicroserviceApi> {

    public CommunicationsXmlValidationService() {
        super("CommunicationsXmlValidation");
    }

    public String validateMaximoWorkOrder(MaximoDocument workOrder) {
        return microservice.validateMaximoWorkOrder(workOrder);
    }
}
