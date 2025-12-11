package logicole.servers.workorder.dao;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workorder.Severity;
import logicole.common.datamodels.workorder.SeverityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SeverityDao extends BaseWorkOrderDao<Severity> {

    private static final String COLLECTION_NAME = "Severity";
    private static final boolean ALLOW_DELETE = false;
    private static final String ACTIVE = "isActive";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public SeverityDao() {
        super(Severity.class, COLLECTION_NAME, SeverityRef.class, ALLOW_DELETE);
    }

    public List<Severity> getActiveSeverities() {
        Query<Severity> query = getQuery();
        query.field(ACTIVE).equal(true);
        query.order(Sort.ascending("name"));
        return query.asList();
    }

    public Severity findByNameIgnoreCase(String name) {
        Query<Severity> query = getQuery();
        query.field("name").equalIgnoreCase(name);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
