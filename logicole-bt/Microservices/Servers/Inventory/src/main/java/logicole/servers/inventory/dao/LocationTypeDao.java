package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.LocationType;
import logicole.common.datamodels.inventory.LocationTypeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class LocationTypeDao extends BaseInventoryDao<LocationType>{

    private static final String COLLECTION_NAME = "LocationType";
    private static final boolean ALLOW_DELETE = false;
    
    public LocationTypeDao() { super(LocationType.class, COLLECTION_NAME, LocationTypeRef.class, ALLOW_DELETE); }

    public LocationType getStandardLocationType() {
        Query<LocationType> query = getQuery();
        query.field("name").equal("Standard");
        return query.get();
    }

}
