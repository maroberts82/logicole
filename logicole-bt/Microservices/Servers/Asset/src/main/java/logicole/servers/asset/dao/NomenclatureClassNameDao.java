package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.NomenclatureClassName;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class NomenclatureClassNameDao extends BaseAssetDao<NomenclatureClassName> {
    private static final String COLLECTION_NAME = "NomenclatureClassName";
    private static final boolean ALLOW_DELETE = false;
    private static final String IS_ACTIVE = "isActive";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";

    public NomenclatureClassNameDao() {
        super(NomenclatureClassName.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<NomenclatureClassName> getNomenclatureClassNames(List<String> nodeIds) {
        Query<NomenclatureClassName> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        if (!ListUtil.isEmpty(nodeIds)) {
            query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        }
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
