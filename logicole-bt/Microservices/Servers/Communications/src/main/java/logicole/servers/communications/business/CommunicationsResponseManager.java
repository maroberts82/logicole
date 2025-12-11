package logicole.servers.communications.business;


import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.CommunicationResponseDao;
import logicole.servers.communications.dao.CommunicationsMaximoResponseDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CommunicationsResponseManager extends BaseManager {

    @Inject
    private CommunicationResponseDao communicationResponseDao;
    @Inject
    private CommunicationsMaximoResponseDao communicationsMaximoResponseDao;

    public CommunicationResponse getCommunicationResponseById(String id) {
        return communicationResponseDao.getCommunicationResponseById(id);
    }

    public List<CommunicationResponse> getCommunicationResponseList(String organizationId) {
        List<? extends CommunicationResponse> commsResponseList =
                communicationResponseDao.getCommunicationResponseList(organizationId);
        return (List<CommunicationResponse>) commsResponseList;
    }

    public CommunicationResponse getCommunicationResponseByImageDataId(String imageDataid) {
        return communicationResponseDao.getCommunicationResponseByImageDataId(imageDataid);
    }

    public CommunicationResponse saveCommunicationResponse(CommunicationResponse response) {
        if (response != null) {
            if (StringUtil.isEmptyOrNull(response.getId())) {
                response = communicationResponseDao.insert(response);
            } else
                response = communicationResponseDao.update(response);
        }

        return response;
    }

    public CommunicationsMaximoResponse getCommunicationsMaximoResponseById(String id) {
        return communicationsMaximoResponseDao.getCommunicationsMaximoResponseById(id);
    }

    public List<CommunicationsMaximoResponse> getCommunicationsMaximoResponseList(String organizationId) {
        return communicationsMaximoResponseDao.getCommunicationsMaximoResponseList(organizationId);
    }

    public CommunicationsMaximoResponse getCommunicationsMaximoResponseByRequestUuid(String requestUuid) {
        return communicationsMaximoResponseDao.getCommunicationsMaximoResponseByRequestUuid(requestUuid);
    }

    public CommunicationsMaximoResponse saveMaximoResponse(CommunicationsMaximoResponse maximoResponse) {
        return communicationsMaximoResponseDao.saveMaximoResponse(maximoResponse);
    }

    public void updateCommunicationResponseNodeRef(OrganizationRef organizationRef) {
        communicationResponseDao.updateCommunicationResponseNodeRef(organizationRef);
        communicationsMaximoResponseDao.updateCommunicationMaximoResponseNodeRef(organizationRef);
    }
}