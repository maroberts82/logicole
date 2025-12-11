package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.lookupdata.ZoneType;
import logicole.common.datamodels.space.lookupdata.ZoneTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ZoneTypeDao extends BaseSpaceDao<ZoneType> {

    private static final String COLLECTION_NAME = "ZoneType";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ZoneTypeDao() {
        super(ZoneType.class, COLLECTION_NAME, ZoneTypeRef.class, false);
    }

    public ZoneType findByName(String name) {
        Query<ZoneType> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
