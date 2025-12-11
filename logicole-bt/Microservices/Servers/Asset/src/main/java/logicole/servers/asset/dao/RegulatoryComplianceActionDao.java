package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceAction;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceActionRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class RegulatoryComplianceActionDao extends BaseAssetDao<RegulatoryComplianceAction> {

    private static final String COLLECTION_NAME = "RegulatoryComplianceAction";
    private static final boolean ALLOW_DELETE = false;

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    private static final String NAME = "name";

    public RegulatoryComplianceActionDao() {
        super(RegulatoryComplianceAction.class, COLLECTION_NAME, RegulatoryComplianceActionRef.class, ALLOW_DELETE);
    }

    public RegulatoryComplianceAction findByNameIgnoreCase(String name) {
        Query<RegulatoryComplianceAction> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        return query.get();
    }

    public List<RegulatoryComplianceAction> getRegulatoryComplianceActions() {
        Query<RegulatoryComplianceAction> query = getQuery();
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
