package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsResponseMicroserviceApi;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsResponseManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CommunicationsResponseMicroservice extends Microservice implements ICommunicationsResponseMicroserviceApi {

    @Inject
    private CommunicationsResponseManager communicationsResponseManager;

    public CommunicationsResponseMicroservice() {
        super("Communications Response");
    }


    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = communicationsResponseManager;
    }

    @Override
    public CommunicationResponse getCommunicationResponseById(String id) {
        return communicationsResponseManager.getCommunicationResponseById(id);
    }

    @Override
    public List<CommunicationResponse> getCommunicationResponseList(String organizationId) {
        return communicationsResponseManager.getCommunicationResponseList(organizationId);
    }

    @Override
    public List<CommunicationResponse> getCommunicationResponseListForOrganizationId(String organizationId) {
        return communicationsResponseManager.getCommunicationResponseList(organizationId);
    }

    @Override
    public CommunicationResponse getCommunicationResponseByImageDataId(String imageDataId) {
        return communicationsResponseManager.getCommunicationResponseByImageDataId(imageDataId);
    }

    @Override
    public CommunicationResponse saveCommunicationResponse(CommunicationResponse response) {
        return communicationsResponseManager.saveCommunicationResponse(response);
    }

    @Override
    public CommunicationsMaximoResponse getCommunicationsMaximoResponseById(String id) {
        return communicationsResponseManager.getCommunicationsMaximoResponseById(id);
    }

    @Override
    public List<CommunicationsMaximoResponse> getCommunicationsMaximoResponseList(String organizationId) {
        return communicationsResponseManager.getCommunicationsMaximoResponseList(organizationId);
    }

    @Override
    public CommunicationsMaximoResponse getCommunicationsMaximoResponseByRequestUuid(String requestUuid) {
        return communicationsResponseManager.getCommunicationsMaximoResponseByRequestUuid(requestUuid);
    }

    @Override
    public CommunicationsMaximoResponse saveMaximoResponse(CommunicationsMaximoResponse maximoResponse) {
        return communicationsResponseManager.saveMaximoResponse(maximoResponse);
    }

    @Override
    public void updateCommunicationResponseNodeRef(OrganizationRef organizationRef) {
        communicationsResponseManager.updateCommunicationResponseNodeRef(organizationRef);
    }
}
