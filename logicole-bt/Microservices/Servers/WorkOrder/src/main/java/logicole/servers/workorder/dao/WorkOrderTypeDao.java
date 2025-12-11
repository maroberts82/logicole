package logicole.servers.workorder.dao;

import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workorder.WorkOrderType;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class WorkOrderTypeDao extends BaseWorkOrderDao<WorkOrderType> {

    private static final String COLLECTION_NAME = "WorkOrderType";
    private static final boolean ALLOW_DELETE = false;
    private static final String ACTIVE = "isActive";
    private static final String NAME = "name";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public WorkOrderTypeDao() {
        super(WorkOrderType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<WorkOrderType> getActiveWorkOrderTypes(EMaintenanceDomain domain) {
        Query<WorkOrderType> query = getQuery();
        query.field(ACTIVE).equal(true);
        includeDomainQueryFilter(query, domain);
        query.order(Sort.ascending(NAME));
        return query.asList();
    }

    public WorkOrderType findByNameIgnoreCase(String name, EMaintenanceDomain domain) {
        Query<WorkOrderType> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        includeDomainQueryFilter(query, domain);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
