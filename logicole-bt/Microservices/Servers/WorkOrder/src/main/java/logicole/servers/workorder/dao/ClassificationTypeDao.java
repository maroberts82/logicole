package logicole.servers.workorder.dao;

import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workorder.ClassificationType;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ClassificationTypeDao extends BaseWorkOrderDao<ClassificationType> {

    private static final String COLLECTION_NAME = "ClassificationType";
    private static final boolean ALLOW_DELETE = false;
    private static final String ACTIVE = "isActive";
    private static final String NAME = "name";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ClassificationTypeDao() {
        super(ClassificationType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<ClassificationType> getActiveClassificationTypes(EMaintenanceDomain domain) {
        Query<ClassificationType> query = getQuery();
        query.field(ACTIVE).equal(true);
        includeDomainQueryFilter(query, domain);
        query.order(Sort.ascending(NAME));
        return query.asList();
    }

    public ClassificationType findByNameIgnoreCase(String name, EMaintenanceDomain domain) {
        Query<ClassificationType> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        query.field(ACTIVE).equal(true);
        includeDomainQueryFilter(query, domain);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
