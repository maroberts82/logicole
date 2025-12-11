package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Date;

import java.util.List;

@Dependent
public class ModalityDao extends BaseAssetDao<Modality> {

    private static final String COLLECTION_NAME = "Modality";
    private static final boolean ALLOW_DELETE = false;

    private static final String ID_FIELD = "_id";
    private static final String IS_ACTIVE = "isActive";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String REVISED_BY = "revisedBy";
    private static final String REVISED_BY_DATE = "revisedByDate";

    public ModalityDao() {
        super(Modality.class, COLLECTION_NAME, ModalityRef.class, ALLOW_DELETE);
    }

    public List<Modality> getModalitiesByAgency(String agencyId) {
        Query<Modality> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(agencyId);
        query.field(IS_ACTIVE).equal(true);

        return query.asList();
    }

    public Modality findByNameAndOrg(String name, String orgId) {
        Query<Modality> query = getQuery();
        query.field(NAME).equal(name);
        query.field(MANAGED_BY_NODE_ID).equal(orgId);
        return query.get();
    }

    public Modality setModalityIsActive(String id, boolean isActive, String name) {
        UpdateOperations<Modality> op = getDatabaseOperation();
        op.set(IS_ACTIVE, isActive);
        op.set(REVISED_BY_DATE, new Date());
        op.set(REVISED_BY, name);
        return findOneAndUpdate(id, op);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
