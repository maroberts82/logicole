package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.Status;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StatusDao extends BaseAssemblageDao<Status> {

    private static final String COLLECTION_NAME = "Status";

    private static final String PRIORITY_ID = "_id";
    private static final String VALUE = "value";

    public StatusDao() {
        super(Status.class, COLLECTION_NAME);
    }

    public List<Status> getStatusOptions() {
        Query<Status> query = getQuery();
        return query.asList();
    }
}
