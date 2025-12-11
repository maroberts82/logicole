package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Shipment;
import  logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ShipmentDao extends BaseInventoryDao<Shipment> {

    private static final String COLLECTION_NAME = "Shipment";
    public static final boolean ALLOW_DELETE = false;

    public ShipmentDao() {
        super(Shipment.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<Shipment> getInShipments() {
        Query<Shipment> query = getQuery();
        query.field("shipmentDirection").equal("INBOUND");
        return query.asList();
    }

    public List<Shipment> getOutShipments() {
        Query<Shipment> query = getQuery();
        query.field("shipmentDirection").equal("OUTBOUND");
        return query.asList();
    }

}
