package logicole.common.servers.persistence;

import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class BusinessEventHistoryDao extends BaseMongoDao<BusinessEventHistory> {

    public BusinessEventHistoryDao() {
        this.setClassType(BusinessEventHistory.class);
        this.collectionName = "BusinessEventHistory";
        this.setAllowDelete(false);
    }

    public void setDatabaseInfo(String databaseName) {
        this.databaseName = databaseName;
        this.initializeDatabase();
    }

    public List<BusinessEventHistory> findByReferencObjectId(String id) {
        Query<BusinessEventHistory> query = getQuery();
        query.field("referencObjectId").equal(id);
        return query.asList();
    }
}
