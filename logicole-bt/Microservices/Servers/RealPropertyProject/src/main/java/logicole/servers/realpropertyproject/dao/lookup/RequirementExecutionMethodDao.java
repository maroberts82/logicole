package logicole.servers.realpropertyproject.dao.lookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementExecutionMethod;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementExecutionMethodRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import javax.enterprise.context.Dependent;

@Dependent
public class RequirementExecutionMethodDao extends BaseProjectDao<RequirementExecutionMethod> {
    private static final String COLLECTION_NAME = "RequirementExecutionMethod";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public RequirementExecutionMethodDao() {
        super(RequirementExecutionMethod.class, COLLECTION_NAME, RequirementExecutionMethodRef.class, false);
    }

    public RequirementExecutionMethod findByCode(String code) {
        Query<RequirementExecutionMethod> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
