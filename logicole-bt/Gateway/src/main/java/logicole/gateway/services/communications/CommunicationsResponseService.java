package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsResponseMicroserviceApi;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class CommunicationsResponseService extends BaseGatewayService<ICommunicationsResponseMicroserviceApi> {
    public CommunicationsResponseService() { super("CommunicationsResponse"); }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }


    public CommunicationResponse getCommunicationResponseById(String id) {
        return microservice.getCommunicationResponseById(id);
    }

    public List<CommunicationResponse> getCommunicationResponseList() {
        CurrentUser currentUser = this.getCurrentUser();
        return microservice.getCommunicationResponseList(currentUser.profile.currentNodeRef.id);
    }

    public List<CommunicationResponse> getCommunicationResponseListForOrganizationId(String organizationId) {
        return microservice.getCommunicationResponseList(organizationId);
    }

    public CommunicationResponse getCommunicationResponseByImageDataId(String imageDataId) {
        return microservice.getCommunicationResponseByImageDataId(imageDataId);
    }

    public CommunicationResponse saveCommunicationResponse(CommunicationResponse response) {
        return microservice.saveCommunicationResponse(response);
    }

    public CommunicationsMaximoResponse getCommunicationsMaximoResponseById(String id) {
        return microservice.getCommunicationsMaximoResponseById(id);
    }

    public List<CommunicationsMaximoResponse> getCommunicationsMaximoResponseList(String organizationId) {
        return microservice.getCommunicationsMaximoResponseList(organizationId);
    }

    public CommunicationsMaximoResponse getCommunicationsMaximoResponseByRequestUuid(String requestUuid) {
        return microservice.getCommunicationsMaximoResponseByRequestUuid(requestUuid);
    }

    public CommunicationsMaximoResponse saveMaximoResponse(CommunicationsMaximoResponse maximoResponse) {
        return microservice.saveMaximoResponse(maximoResponse);
    }

    public void updateCommunicationResponseNodeRef(OrganizationRef organizationRef) {
        microservice.updateCommunicationResponseNodeRef(organizationRef);
    }
}
