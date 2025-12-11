package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.lookupdata.SpaceType;
import logicole.common.datamodels.space.lookupdata.SpaceTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class SpaceTypeDao extends BaseSpaceDao<SpaceType> {

    private static final String COLLECTION_NAME = "SpaceType";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public SpaceTypeDao() {
        super(SpaceType.class, COLLECTION_NAME, SpaceTypeRef.class, false);
    }

    public SpaceType findByName(String name) {
        Query<SpaceType> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }

    public SpaceType findBySubtype(String code) {
        Query<SpaceType> query = getQuery();
        query.field("subtypes.code").equal(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
