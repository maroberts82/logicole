package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttribute;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttributeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;
import javax.enterprise.context.Dependent;

@Dependent
public class FacilityAttributeDao extends BaseLookUpDataDao<FacilityAttribute> {
    private static final String COLLECTION_NAME = "FacilityAttribute";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public FacilityAttributeDao() {
        super(FacilityAttribute.class, COLLECTION_NAME, FacilityAttributeRef.class, false);
    }

    public FacilityAttribute findByCode(String code) {
        Query<FacilityAttribute> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
