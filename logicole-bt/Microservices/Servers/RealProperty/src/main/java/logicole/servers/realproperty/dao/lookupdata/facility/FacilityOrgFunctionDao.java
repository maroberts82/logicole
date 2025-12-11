package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityOrgFunction;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityOrgFunctionRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class FacilityOrgFunctionDao extends BaseLookUpDataDao<FacilityOrgFunction> {
    private static final String COLLECTION_NAME = "FacilityOrgFunction";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    private static final boolean ALLOW_DELETE = true;

    public FacilityOrgFunctionDao() {
        super(FacilityOrgFunction.class, COLLECTION_NAME, FacilityOrgFunctionRef.class, ALLOW_DELETE);
    }

    public FacilityOrgFunction findByCode(String description) {
        Query<FacilityOrgFunction> query = getQuery();
        query.field("description").equal(description);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}