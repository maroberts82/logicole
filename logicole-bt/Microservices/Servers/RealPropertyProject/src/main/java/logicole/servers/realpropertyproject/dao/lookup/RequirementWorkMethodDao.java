package logicole.servers.realpropertyproject.dao.lookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementWorkMethod;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementWorkMethodRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import javax.enterprise.context.Dependent;

@Dependent
public class RequirementWorkMethodDao extends BaseProjectDao<RequirementWorkMethod> {
    private static final String COLLECTION_NAME = "RequirementWorkMethod";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public RequirementWorkMethodDao() {
        super(RequirementWorkMethod.class, COLLECTION_NAME, RequirementWorkMethodRef.class, false);
    }

    public RequirementWorkMethod findByCode(String code) {
        Query<RequirementWorkMethod> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
