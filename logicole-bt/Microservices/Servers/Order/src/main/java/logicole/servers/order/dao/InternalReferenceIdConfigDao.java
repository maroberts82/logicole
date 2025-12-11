package logicole.servers.order.dao;


import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.datamodels.order.order.InternalReferenceIdConfig;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;


@Dependent
public class InternalReferenceIdConfigDao extends BaseOrderDao<InternalReferenceIdConfig> {

    private static final String COLLECTION_NAME = "InternalReferenceIdConfig";

    public InternalReferenceIdConfigDao() {
        super(InternalReferenceIdConfig.class, COLLECTION_NAME);
    }

    public InternalReferenceIdConfig getInternalReferenceIdConfig(String nodeId) {
        Query<InternalReferenceIdConfig> query = getQuery();
        query.filter("type", "ORDER");
        query.field("nodeRef.id").equal(nodeId);
        return query.get();
    }

    public Integer getInternalReferenceIdentifierNextNumber(String nodeIdentifier) {
        Query<InternalReferenceIdConfig> query = getQuery();
        query.field("nodeRef.nodeIdentifier").equal(nodeIdentifier);
        UpdateOperations updateOperations = getDatabaseOperation();
        updateOperations.inc("last");
        InternalReferenceIdConfig internalReferenceIdConfig = findOneAndUpdate(query, updateOperations);
        if (internalReferenceIdConfig != null) {
            return internalReferenceIdConfig.last;
        }
        return 1;
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs("nodeRef", organizationRef);
    }
}