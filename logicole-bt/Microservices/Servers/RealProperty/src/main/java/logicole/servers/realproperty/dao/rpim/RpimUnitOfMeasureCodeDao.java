package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimUnitOfMeasureCode;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimUnitOfMeasureCodeDao extends BaseLookUpDataDao<RpimUnitOfMeasureCode> {

    private static final String COLLECTION_NAME = "RpimUnitOfMeasureCode";
    private static final boolean ALLOW_DELETE = true;

    public RpimUnitOfMeasureCodeDao() {
        super(RpimUnitOfMeasureCode.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimUnitOfMeasureCode findByCode(String code) {

        Query<RpimUnitOfMeasureCode> query = getQuery();
        query.field("code").equal(code);
        RpimUnitOfMeasureCode rpimUnitOfMeasureCode = query.get();

        return rpimUnitOfMeasureCode;
    }
}
