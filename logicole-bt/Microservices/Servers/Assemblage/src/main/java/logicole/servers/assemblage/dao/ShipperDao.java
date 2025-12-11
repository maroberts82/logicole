package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.Shipper;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ShipperDao extends BaseAssemblageDao<Shipper> {

    private static final String COLLECTION_NAME = "Shipper";

    private static final String SHIPPER_CODE = "shipperCode";
    private static final String SHIPPER_ID = "_id";
    private static final String SHIPPER_NAME = "shipperName";
    private static final String SHIPPER_ACCOUNT_NUMBER = "shipperAccountNumber";
    private static final String SHIPPER_URL = "shipperUrl";
    private static final String IS_ACTIVE = "isActive";



    public ShipperDao() {
        super(Shipper.class, COLLECTION_NAME);
    }

    public List<Shipper> getShipperOptions() {
        Query<Shipper> query = getQuery();
        return query.asList();
    }
}
