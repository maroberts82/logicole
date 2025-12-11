package logicole.servers.abi.dao.staging;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.abi.staging.MmcProductIdentifierMapRecord;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;

@Dependent
public class MmcProductIdentifierMapDao extends BaseAbiDao<MmcProductIdentifierMapRecord> {

    public MmcProductIdentifierMapDao() {
        super(MmcProductIdentifierMapRecord.class, "mmcProductIdentifierMap");
    }

    private MmcProductIdentifierMapRecord findByOldMmcProductIdentifier(Integer oldMmcProductIdentifier) {
        Query<MmcProductIdentifierMapRecord> query = this.getQuery();
        query.criteria("mmcProductIdentifierOld").equal(oldMmcProductIdentifier);
        return query.get();
    }

    public boolean doesOldMmcProductIdentifierExist(Integer oldMmcProductIdentifier) {
        boolean doesOldMmcProductIdentifierExist;
        Query<MmcProductIdentifierMapRecord> query = this.getQuery();
        query.criteria("mmcProductIdentifierOld").equal(oldMmcProductIdentifier);
        long numItems = query.count();
        doesOldMmcProductIdentifierExist = (numItems > 0);
        return doesOldMmcProductIdentifierExist;
    }

    public Integer getNewMmcProductIdentifier(Integer oldMmcProductIdentifier) {
        Integer newMmcProductIdentifier = oldMmcProductIdentifier;
        MmcProductIdentifierMapRecord record = findByOldMmcProductIdentifier(oldMmcProductIdentifier);
        if (record != null) {
            newMmcProductIdentifier = record.mmcProductIdentifier;
        }
        return newMmcProductIdentifier;
    }

    public DeleteResult deleteByOldAndNewMmc(Integer oldMmcProductIdentifier, Integer newMmcProductIdentifier){
        Query<MmcProductIdentifierMapRecord> query = this.getQuery();
        query.criteria("mmcProductIdentifierOld").equal(oldMmcProductIdentifier);
        query.criteria("mmcProductIdentifier").equal(newMmcProductIdentifier);

        return deleteMany(query.getFilter());
    }
}
