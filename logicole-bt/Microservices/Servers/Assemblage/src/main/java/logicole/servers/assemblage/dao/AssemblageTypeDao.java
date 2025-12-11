package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.AssemblageType;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssemblageTypeDao extends BaseAssemblageDao<AssemblageType> {

    private static final String COLLECTION_NAME = "AssemblageType";

    private static final String PRIORITY_ID = "_id";
    private static final String VALUE = "value";

    public AssemblageTypeDao() {
        super(AssemblageType.class, COLLECTION_NAME);
    }

    public List<AssemblageType> getAssemblageTypeOptions() {
        Query<AssemblageType> query = getQuery();
        return query.asList();
    }
}
