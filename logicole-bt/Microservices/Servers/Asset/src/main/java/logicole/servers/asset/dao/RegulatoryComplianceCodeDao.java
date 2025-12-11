package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceCode;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceCodeRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class RegulatoryComplianceCodeDao extends BaseAssetDao<RegulatoryComplianceCode> {

    private static final String COLLECTION_NAME = "RegulatoryComplianceCode";
    private static final boolean ALLOW_DELETE = false;

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    private static final String NAME = "name";

    public RegulatoryComplianceCodeDao() {
        super(RegulatoryComplianceCode.class, COLLECTION_NAME, RegulatoryComplianceCodeRef.class, ALLOW_DELETE);
    }

    public RegulatoryComplianceCode findByNameIgnoreCase(String name) {
        Query<RegulatoryComplianceCode> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        return query.get();
    }

    public List<RegulatoryComplianceCode> getRegulatoryComplianceCodes() {
        Query<RegulatoryComplianceCode> query = getQuery();
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
