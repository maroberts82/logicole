package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Shipper;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ShipperDao extends BaseInventoryDao<Shipper> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "Shipper";

    public ShipperDao() {
        super(Shipper.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public Shipper findByName(String shipperName) {
        Query<Shipper> query = getQuery();
        query.field("name").equal(shipperName);
        return query.get();
    }

}
