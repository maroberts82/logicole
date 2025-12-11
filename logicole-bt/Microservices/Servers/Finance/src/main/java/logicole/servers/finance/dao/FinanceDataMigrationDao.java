package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;

@Dependent
public class FinanceDataMigrationDao extends BaseFinanceDao<FundingNode> {
    private static final String COLLECTION_NAME = "FundingNode";

    public FinanceDataMigrationDao() {
        super(FundingNode.class, COLLECTION_NAME, FundingNodeRef.class);
    }

    public FundingNode getFundingNodeByMigrationKey(String key) {
        Query<FundingNode> query = getQuery();
        query.field("migrationKey").equal(key);
        return query.get();
    }

    public FundingNode getFundingNodeByChildMigrationKey(String migrationKey) {
        Query<FundingNode> query = getQuery();
        query.field("children.migrationKey").equal(migrationKey);
        return query.get();
    }

    public FundingNode addFundingNodeChild(ObjectId nodeId, FundingNodeChild child) {
        Query<FundingNode> query = getQuery();
        query.field("_id").equal(nodeId);

        UpdateOperations<FundingNode> ops = getDatabaseOperation();
        ops.push("children", child);
        update(query, ops);
        return null;
    }
}
