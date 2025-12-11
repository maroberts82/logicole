package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.PackType;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PackTypeDao extends BaseAssemblageDao<PackType> {

    private static final String COLLECTION_NAME = "PackType";

    private static final String PRIORITY_ID = "_id";
    private static final String VALUE = "value";

    public PackTypeDao() {
        super(PackType.class, COLLECTION_NAME);
    }

    public List<PackType> getPackTypeOptions() {
        Query<PackType> query = getQuery();
        return query.asList();
    }
}
