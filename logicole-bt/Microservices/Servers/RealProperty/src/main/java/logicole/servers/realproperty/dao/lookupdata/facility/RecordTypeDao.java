package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.RecordType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RecordTypeDao extends BaseLookUpDataDao<RecordType> {

    private static final String COLLECTION_NAME = "RecordType";
    private static final boolean ALLOW_DELETE = true;

    public RecordTypeDao() {
        super(RecordType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RecordType findByCode(String code) {

        Query<RecordType> query = getQuery();
        query.field("code").equal(code);
        RecordType recordType = query.get();

        return recordType;
    }
}
