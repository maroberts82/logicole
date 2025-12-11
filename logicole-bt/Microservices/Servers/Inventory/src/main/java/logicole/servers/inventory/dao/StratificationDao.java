package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Stratification;
import logicole.common.datamodels.inventory.StratificationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StratificationDao extends BaseInventoryDao<Stratification> {
    
    private static final String COLLECTION_NAME = "Stratification";
    private static final boolean ALLOW_DELETE = false;
    private static final String NAME = "name";
    
    public StratificationDao() {
        super(Stratification.class, COLLECTION_NAME, StratificationRef.class, ALLOW_DELETE);
    }

    public Stratification getStratificationByName(String name) {
        Query<Stratification> query = getQuery();
        query.field(NAME).equal(name);
        return query.get();
    }

    public List<Stratification> getStratificationsByModule(String module) {
        Query<Stratification> query = getQuery();
        query.field(NAME).regexMatch("^" + module);
        return query.asList();
    }

}
