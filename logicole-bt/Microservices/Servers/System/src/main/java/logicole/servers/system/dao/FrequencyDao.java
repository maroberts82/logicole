package logicole.servers.system.dao;

import logicole.common.datamodels.system.frequency.Frequency;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FrequencyDao extends BaseSystemDao<Frequency> {

    private static final String COLLECTION_NAME = "Frequency";
    private static final boolean ALLOW_DELETE = false;
    private static final String NAME = "name";

    public FrequencyDao() {  super(Frequency.class, COLLECTION_NAME, FrequencyRef.class, ALLOW_DELETE); }
    
    public Frequency findByNameIgnoreCase(String name) {
        Query<Frequency> query = getQuery();
        query.field("name").equalIgnoreCase(name);
        return query.get();
    }

    @Override
    public List<Frequency> findAll() {
        Query<Frequency> query = getQuery();
        return query.asList();
    }

    public boolean doesNameExist(Frequency frequency, boolean isUpdate) {
        Query<Frequency> query = getQuery();
        query.field(NAME).equalIgnoreCase(frequency.name);
        if (isUpdate) {
            query.field("_id").notEqual(new ObjectId(frequency.getId()));
        }
        return query.count() > 0;
    }

}
