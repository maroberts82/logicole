package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.lookup.MilitaryStandard1691;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691Ref;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691Summary;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MilitaryStandard1691Dao extends BaseAssetDao<MilitaryStandard1691> {
    private static final String COLLECTION_NAME = "MilitaryStandard1691";
    private static final boolean ALLOW_DELETE = false;

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public MilitaryStandard1691Dao() {
        super(MilitaryStandard1691.class, COLLECTION_NAME, MilitaryStandard1691Ref.class, ALLOW_DELETE);
    }

    public List<MilitaryStandard1691Summary> getAllMilitaryStandard1691() {
        Query<MilitaryStandard1691> query = getQuery();
        return query.asList();
    }

    public MilitaryStandard1691 findByJsn(String jsn) {
        Query<MilitaryStandard1691> query = getQuery();
        query.field("jsn").equal(jsn);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
