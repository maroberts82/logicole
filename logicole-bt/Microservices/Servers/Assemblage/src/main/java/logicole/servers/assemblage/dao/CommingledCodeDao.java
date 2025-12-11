package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.CommingledCode;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CommingledCodeDao extends BaseAssemblageDao<CommingledCode> {

    private static final String COLLECTION_NAME = "CommingledCode";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";

    public CommingledCodeDao() {  super(CommingledCode.class, COLLECTION_NAME); }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<CommingledCode> getAllCommingledCodesInScope(OrganizationRef currentNodeRef) {
        Query<CommingledCode> query = getQuery();
        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeRef.ancestry, StringUtil.EIncludeEmpty.No);
        if (!currentNodeRef.id.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRef.id.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.criteria(MANAGED_BY_NODE_REF_ID).hasAnyOf(currentNodeAncestorIds);
        }
        return query.asList();
    }
}
