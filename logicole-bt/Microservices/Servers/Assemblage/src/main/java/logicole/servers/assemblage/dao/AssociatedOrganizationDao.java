package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.AssociatedOrganization;
import logicole.common.datamodels.assemblage.AssociatedOrganizationRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssociatedOrganizationDao extends BaseAssemblageDao<AssociatedOrganization> {

    private static final String COLLECTION_NAME = "AssociatedOrganization";

    private static final String ASSOCIATED_ORGANIZATION_CODE = "code";
    private static final String ASSOCIATED_ORGANIZATION_NAME = "name";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public AssociatedOrganizationDao() {
        super(AssociatedOrganization.class, COLLECTION_NAME, AssociatedOrganizationRef.class);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<AssociatedOrganization> getAssociatedOrganizations() {
        Query<AssociatedOrganization> query = getQuery();
        query.order(Sort.ascending(ASSOCIATED_ORGANIZATION_NAME));
        return query.asList();
    }

    public AssociatedOrganization getAssociatedOrganizationByCode(String associatedOrganizationCode) {
        Query<AssociatedOrganization> query = getQuery();
        query.field(ASSOCIATED_ORGANIZATION_CODE).equal(associatedOrganizationCode);
        return query.get();
    }
}