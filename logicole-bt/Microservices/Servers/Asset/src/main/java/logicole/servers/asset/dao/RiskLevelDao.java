package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.RiskLevel;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class RiskLevelDao extends BaseAssetDao<RiskLevel> {
    private static final String COLLECTION_NAME = "RiskLevel";
    private static final boolean ALLOW_DELETE = false;
    
    public RiskLevelDao() {  super(RiskLevel.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<RiskLevel> getAllRiskLevelRecords() {
        Query<RiskLevel> query = getQuery();
        return query.asList();
    }
}
