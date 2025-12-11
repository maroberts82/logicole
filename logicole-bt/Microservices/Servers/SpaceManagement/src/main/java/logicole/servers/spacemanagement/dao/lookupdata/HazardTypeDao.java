package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.lookupdata.*;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class HazardTypeDao extends BaseSpaceDao<HazardType> {

    private static final String COLLECTION_NAME = "HazardType";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public HazardTypeDao() {
        super(HazardType.class, COLLECTION_NAME, HazardTypeRef.class, false);
    }

    public HazardType findByName(String name) {
        Query<HazardType> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

}
