package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.LegacyDmlssHistory;

import javax.enterprise.context.Dependent;

@Dependent
public class LegacyDmlssHistoryDao extends BaseDmlssDao<LegacyDmlssHistory> {
    public LegacyDmlssHistoryDao() {
        super(LegacyDmlssHistory.class, "LegacyDmlssHistory", true);
    }
}
