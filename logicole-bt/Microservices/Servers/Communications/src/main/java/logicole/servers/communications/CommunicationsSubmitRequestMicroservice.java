package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsSubmitRequestMicroserviceApi;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.pricelookup.InboundTranslationResponse;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsManager;
import logicole.servers.communications.business.CommunicationsXmlValidationManager;
import logicole.servers.communications.business.DaasAcceptanceManager;
import logicole.servers.communications.business.DmlssAcceptanceManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;

@ApplicationScoped
public class CommunicationsSubmitRequestMicroservice extends Microservice implements ICommunicationsSubmitRequestMicroserviceApi {
    @Inject
    CommunicationsManager communicationsManager;
    @Inject
    DmlssAcceptanceManager dmlssAcceptanceManager;
    @Inject
    CommunicationsXmlValidationManager xmlValidationManager;

    @Inject
    private DaasAcceptanceManager daasAcceptanceManager;

    public CommunicationsSubmitRequestMicroservice() {
        super("Communications Submit Request");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = communicationsManager;
    }

    @Override
    public String submitExternalEdiForAcceptance(@QueryParam("ediData") String ediData) {
        return daasAcceptanceManager.acceptExternalEdiDocument(ediData);
    }

    @Override
    public String submitExternalEdiForAcceptance(HttpIncomingWrapper daasData) {
        return daasAcceptanceManager.acceptExternalEdiDocument(daasData);
    }

    @Override
    public String submitExternalEcatForAcceptance(HttpIncomingWrapper daasData) {
        return daasAcceptanceManager.acceptExternalEcat(daasData);
    }

    @Override
    public String submitExternalGfebsForAcceptance(HttpIncomingWrapper externalData) {
        return xmlValidationManager.validateGFEBSDocument(externalData);
    }

    @Override
    public InboundTranslationResponse submitExternalEdiDataForAcceptance(HttpIncomingWrapper daasData) {
        return daasAcceptanceManager.acceptExternalEdiData(daasData);
    }

    @Override
    public String submitDmlssStatusForAcceptance(HttpIncomingWrapper statusData) {
        return dmlssAcceptanceManager.acceptDmlssStatus(statusData);
    }
}
