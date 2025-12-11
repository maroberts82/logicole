package logicole.servers.realpropertyproject.dao.lookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementCategory;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementCategoryRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import javax.enterprise.context.Dependent;

@Dependent
public class RequirementCategoryDao extends BaseProjectDao<RequirementCategory> {
    private static final String COLLECTION_NAME = "RequirementCategory";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public RequirementCategoryDao() {
        super(RequirementCategory.class, COLLECTION_NAME, RequirementCategoryRef.class, false);
    }

    public RequirementCategory findByCode(String code) {
        Query<RequirementCategory> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
