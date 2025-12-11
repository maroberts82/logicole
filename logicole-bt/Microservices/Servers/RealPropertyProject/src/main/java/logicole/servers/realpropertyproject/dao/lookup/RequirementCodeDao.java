package logicole.servers.realpropertyproject.dao.lookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementCode;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementCodeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import javax.enterprise.context.Dependent;

@Dependent
public class RequirementCodeDao extends BaseProjectDao<RequirementCode> {
    private static final String COLLECTION_NAME = "RequirementCode";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public RequirementCodeDao() {
        super(RequirementCode.class, COLLECTION_NAME, RequirementCodeRef.class, false);
    }

    public RequirementCode findByCode(String code) {
        Query<RequirementCode> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
