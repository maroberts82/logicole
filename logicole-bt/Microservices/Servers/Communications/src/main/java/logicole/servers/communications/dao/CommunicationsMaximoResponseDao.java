package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class CommunicationsMaximoResponseDao extends BaseCommunicationsDao<CommunicationsMaximoResponse> {
    private static final String COLLECTION_NAME = "CommunicationsMaximoResponse";
    private static final String ENTITY_ORG_REF_ID = "owningOrgRef.id";
    private static final String ENTITY_ORG_REF = "owningOrgRef";

    public CommunicationsMaximoResponseDao() {
        super(CommunicationsMaximoResponse.class, COLLECTION_NAME);
    }

    public CommunicationsMaximoResponse getCommunicationsMaximoResponseById(String id) {
        return findById(id);
    }

    public List<CommunicationsMaximoResponse> getCommunicationsMaximoResponseList(String organizationId){
        Query<CommunicationsMaximoResponse> query = getQuery();

        query.and(
            query.criteria("owningOrgRef.id").equalIgnoreCase(organizationId)
        );

        query.order(Sort.ascending("submitDate"));

        return query.asList();
    }

    public CommunicationsMaximoResponse getCommunicationsMaximoResponseByRequestUuid(String requestUuid) {
        Query<CommunicationsMaximoResponse> query = getQuery();

        query.and(
            query.criteria("requestUuid").equal(requestUuid)
        );

        return query.get();
    }

    public CommunicationsMaximoResponse saveMaximoResponse(CommunicationsMaximoResponse maximoResponse) {
        CommunicationsMaximoResponse returnResponse;

        if (StringUtil.isBlankOrNull(maximoResponse.getId())) {
            returnResponse = save(maximoResponse);
        } else {
            returnResponse = update(maximoResponse);
        }

        return returnResponse;
    }

    public void updateCommunicationMaximoResponseNodeRef(OrganizationRef organizationRef) {
        Query<CommunicationsMaximoResponse> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(ENTITY_ORG_REF_ID).equal(organizationRef.id);

        UpdateOperations<CommunicationsMaximoResponse> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(ENTITY_ORG_REF, organizationRef);

        update(organizationRefQuery, organizationRefOps);
    }
}
