package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.OperationalStatus;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class OperationalStatusDao extends BaseAssemblageDao<OperationalStatus> {

    private static final String COLLECTION_NAME = "OperationalStatus";

    private static final String CODE = "code";
    private static final String OPERATIONAL_STATUS_ID = "_id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public OperationalStatusDao() {
        super(OperationalStatus.class, COLLECTION_NAME);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<OperationalStatus> getOperationalStatuses() {
        Query<OperationalStatus> query = getQuery();
        query.order(Sort.ascending(CODE));
        return query.asList();
    }
}
