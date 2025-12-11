package logicole.servers.abi.dao.staging;


import logicole.common.datamodels.abi.staging.Utility;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;

@Dependent
public class UtilityDao extends BaseAbiDao<Utility> {

    private static final String ECRI_SERIAL = "ecriSerial";
    private static final String COUNTER = "counter";
    private static final String ROW_TYPE = "rowType";

    public UtilityDao() {
        super(Utility.class, "utility");
    }

    public Utility getConfigurationRecord(String key) {
        Query<Utility> query = getQuery();
        query.criteria(ROW_TYPE).equal("configuration");
        query.criteria("key").equal(key);
        return query.get();
    }

    public Long getNextEcriSerial() {
        Long nextEcriSerial = 1L;
        Query<Utility> query = getQuery();
        query.criteria(ROW_TYPE).equal(COUNTER);
        query.criteria("key").equal(ECRI_SERIAL);
        Utility record = query.get();
        if (record == null) {
            record = new Utility(COUNTER, ECRI_SERIAL, nextEcriSerial.toString());
        } else {
            nextEcriSerial = Long.parseLong(record.value);
            nextEcriSerial++;
        }
        record.value = nextEcriSerial.toString();
        this.update(record);
        return nextEcriSerial;
    }
}
