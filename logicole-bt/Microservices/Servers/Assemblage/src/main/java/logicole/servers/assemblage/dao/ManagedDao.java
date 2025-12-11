package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.Managed;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ManagedDao extends BaseAssemblageDao<Managed> {

    private static final String COLLECTION_NAME = "Managed";

    private static final String CODE = "code";
    private static final String SCOPE_ID = "_id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ManagedDao() {
        super(Managed.class, COLLECTION_NAME);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<Managed> getManaged() {
        Query<Managed> query = getQuery();
        return query.asList();
    }
}
