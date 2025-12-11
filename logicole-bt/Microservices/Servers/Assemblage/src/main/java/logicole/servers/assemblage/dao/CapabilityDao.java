package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.Capability;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CapabilityDao extends BaseAssemblageDao<Capability> {

    private static final String COLLECTION_NAME = "Capability";

    private static final String PRIORITY_ID = "_id";
    private static final String VALUE = "value";

    public CapabilityDao() {
        super(Capability.class, COLLECTION_NAME);
    }

    public List<Capability> getCapabilityOptions() {
        Query<Capability> query = getQuery();
        return query.asList();
    }
}
