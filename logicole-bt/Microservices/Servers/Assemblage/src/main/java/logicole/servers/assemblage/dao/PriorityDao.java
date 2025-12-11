package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.*;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PriorityDao extends BaseAssemblageDao<Priority> {

    private static final String COLLECTION_NAME = "Priority";

    private static final String CODE = "code";
    private static final String PRIORITY_ID = "_id";
    private static final String DESIGNATOR = "designator";
    private static final String VALUE = "value";


    public PriorityDao() {
        super(Priority.class, COLLECTION_NAME);
    }

    public List<Priority> getPriorityOptions() {
        Query<Priority> query = getQuery();
        return query.asList();
    }
}
