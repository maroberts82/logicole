
package logicole.servers.system.dao;

import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class ApplicationHistoryDao extends BaseSystemDao<ApplicationHistory> {

    private static final String COLLECTION_NAME = "ApplicationHistory";
    private static final boolean ALLOW_DELETE = true;

    public ApplicationHistoryDao() {
        super(ApplicationHistory.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<ApplicationHistory> findByInputParameterId(String id) {
        Query<ApplicationHistory> query = getQuery();
        query.field("inputParameters").contains(id);
        return query.asList();
    }

    public List<ApplicationHistory> findByApplication(String application) {
        Query<ApplicationHistory> query = getQuery();
        query.field("application").equal(application);
        return query.asList();
    }

    public List<ApplicationHistory> findByUser(String userId) {
        Query<ApplicationHistory> query = getQuery();
        query.field("requestorId").equal(userId);
        return query.asList();
    }
}
