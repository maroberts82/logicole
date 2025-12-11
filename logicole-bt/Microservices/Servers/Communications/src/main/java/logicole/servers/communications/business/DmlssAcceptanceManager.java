package logicole.servers.communications.business;

import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class DmlssAcceptanceManager extends BaseManager {
    @Inject
    private CommunicationsXmlValidationManager xmlValidationManager;


    public String acceptDmlssStatus(HttpIncomingWrapper statusData) {
        return xmlValidationManager.validateDmlssStatus(statusData);
    }
}
