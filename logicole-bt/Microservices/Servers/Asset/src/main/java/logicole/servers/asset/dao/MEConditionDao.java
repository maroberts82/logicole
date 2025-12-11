package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.dropDownFeeders.MEConditionEntry;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MEConditionDao extends BaseAssetDao<MEConditionEntry> {
    private static final String COLLECTION_NAME = "Condition";
    private static final boolean ALLOW_DELETE = false;

    public MEConditionDao() {  super(MEConditionEntry.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<MEConditionEntry> getAllMEConditionRecords() {
        Query<MEConditionEntry> query = getQuery();
        return query.asList();
    }
}
