package logicole.servers.workorder.dao;

import logicole.common.datamodels.workorder.LaborRateFactor;
import logicole.common.datamodels.workorder.LaborRateFactorRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class LaborRateFactorDao extends BaseWorkOrderDao<LaborRateFactor> {

    private static final String COLLECTION_NAME = "LaborRateFactor";
    private static final boolean ALLOW_DELETE = true;

    public LaborRateFactorDao() {
        super(LaborRateFactor.class, COLLECTION_NAME, LaborRateFactorRef.class, ALLOW_DELETE);
    }

    public LaborRateFactor findByName(String name) {
        Query<LaborRateFactor> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }
}
