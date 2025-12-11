package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class FundingSourceDataMigrationDao extends BaseFinanceDao<FundingSource> {
    private static final String COLLECTION_NAME = "FundingSource";

    public FundingSourceDataMigrationDao() {
        super(FundingSource.class, COLLECTION_NAME, FundingSourceRef.class);
    }

    public FundingSource findByMigrationKey(String fundingSourceMigrationKey) {
        Query<FundingSource> query = getQuery();
        query.field("migrationKey").equal(fundingSourceMigrationKey);
        return query.get();
    }
}
