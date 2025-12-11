package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.ArchiveOrganization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ArchiveOrganizationDao extends BaseOrganizationDao<ArchiveOrganization> {
    private static final String COLLECTION_NAME = "ArchiveOrganization";

    private static final String NAME = "name";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String IDENTIFIER = "identifier";

    public ArchiveOrganizationDao() {
        super(ArchiveOrganization.class, COLLECTION_NAME);
    }

    public void updateOrgRefs(OrganizationRef organizationRef) {
        Query<ArchiveOrganization> query = getQuery();
        query.field(MANAGED_BY_NODE_REF + ".id").equal(organizationRef.getId());
        UpdateOperations<ArchiveOrganization> op = getDatabaseOperation();
        op.set(MANAGED_BY_NODE_REF, organizationRef);
        this.update(query, op);
    }

    public List<ArchiveOrganization> getArchiveOrganizationsAtOrBelow(List<String> userOrgAncestry) {
        Query<ArchiveOrganization> query = getQuery();
        query.field(MANAGED_BY_NODE_REF + ".id").in(userOrgAncestry);
        query.order(NAME);
        return query.asList();
    }

    public List<ArchiveOrganization> getArchiveOrganizationsAtOrAbove(String userOrgId) {
        Query<ArchiveOrganization> query = getQuery();
        query.field(MANAGED_BY_NODE_REF + ".ancestry").contains(userOrgId);
        query.order(NAME);
        return query.asList();
    }

    public List<ArchiveOrganization> getAllArchiveOrganizations() {
        Query<ArchiveOrganization> query = getQuery();
        query.order(NAME);
        return query.asList();
    }

    public ArchiveOrganization getArchiveOrganizationByIdentifier(String identifier) {
        Query<ArchiveOrganization> query = getQuery();
        query.field(IDENTIFIER).contains(identifier);
        return query.get();
    }

}
