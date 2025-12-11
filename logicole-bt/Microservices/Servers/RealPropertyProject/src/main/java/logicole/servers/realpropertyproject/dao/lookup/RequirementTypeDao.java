package logicole.servers.realpropertyproject.dao.lookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementType;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import javax.enterprise.context.Dependent;

@Dependent
public class RequirementTypeDao extends BaseProjectDao<RequirementType> {
    private static final String COLLECTION_NAME = "RequirementType";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public RequirementTypeDao() {
        super(RequirementType.class, COLLECTION_NAME, RequirementTypeRef.class, false);
    }

    public RequirementType findByCode(String code) {
        Query<RequirementType> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
