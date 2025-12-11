package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.ConditionCode;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ConditionCodeDao extends BaseLookUpDataDao<ConditionCode> {

    private static final String COLLECTION_NAME = "ConditionCode";
    private static final boolean ALLOW_DELETE = true;

    public ConditionCodeDao() {
        super(ConditionCode.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public ConditionCode findByCode(String code) {

        Query<ConditionCode> query = getQuery();
        query.field("code").equal(code);
        ConditionCode conditionCode = query.get();

        return conditionCode;
    }
}
