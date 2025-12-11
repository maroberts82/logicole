package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CommunicationResponseDao extends BaseCommunicationsDao<CommunicationResponse> {
    private static final String COLLECTION_NAME = "CommunicationResponse";
    private static final String ENTITY_ORG_REF_ID = "owningOrgRef.id";
    private static final String ENTITY_ORG_REF = "owningOrgRef";

    public CommunicationResponseDao() {
        super(CommunicationResponse.class, COLLECTION_NAME);
    }

    public CommunicationResponse getCommunicationResponseById(String id) {
        return findById(id);
    }

    public List<CommunicationResponse> getCommunicationResponseList(String organizationId){
        Query<CommunicationResponse> query = getQuery();

        query.and(
                query.criteria("owningOrgRef.id").equalIgnoreCase(organizationId)
        );

        query.order(Sort.ascending("submitDate"));

        return query.asList();
    }

    public CommunicationResponse getCommunicationResponseByImageDataId(String imageDataId) {
        Query<CommunicationResponse> query = getQuery();

        query.field("imageDataId").equalIgnoreCase(imageDataId);

        return query.get();
    }

    public void updateCommunicationResponseNodeRef(OrganizationRef organizationRef) {
        Query<CommunicationResponse> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(ENTITY_ORG_REF_ID).equal(organizationRef.id);

        UpdateOperations<CommunicationResponse> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(ENTITY_ORG_REF, organizationRef);

        update(organizationRefQuery, organizationRefOps);
    }
}
