package logicole.servers.workorder.dao;

import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.PriorityGroupRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PriorityGroupDao extends BaseWorkOrderDao<PriorityGroup> {

    private static final String COLLECTION_NAME = "PriorityGroup";
    private static final boolean ALLOW_DELETE = false;
    private static final String ACTIVE = "isActive";
    private static final String PRIORITY = "priority";
    private static final String NAME = "name";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public PriorityGroupDao() {
        super(PriorityGroup.class, COLLECTION_NAME, PriorityGroupRef.class, ALLOW_DELETE);
    }

    public List<PriorityGroup> getActivePriorityGroups(EMaintenanceDomain domain) {
        Query<PriorityGroup> query = getQuery();
        query.order(Sort.ascending(NAME));
        query.field(ACTIVE).equal(true);
        includeDomainQueryFilter(query, domain);
        return query.asList();
    }

    public PriorityGroup findByNameIgnoreCase(String name, EMaintenanceDomain domain) {
        Query<PriorityGroup> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        includeDomainQueryFilter(query, domain);
        return query.get();
    }

    public List<PriorityGroup> getHigherPriorityGroups(Integer priority, EMaintenanceDomain domain) {
        Query<PriorityGroup> query = getQuery();
        query.order(Sort.ascending(NAME));
        query.field(ACTIVE).equal(true);
        query.field(PRIORITY).lessThan(priority);
        includeDomainQueryFilter(query, domain);
        return query.asList();
    }

    public List<PriorityGroup> getLowerPriorityGroups(Integer priority, EMaintenanceDomain domain) {
        Query<PriorityGroup> query = getQuery();
        query.order(Sort.ascending(NAME));
        query.field(ACTIVE).equal(true);
        query.field(PRIORITY).greaterThan(priority);
        includeDomainQueryFilter(query, domain);
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
