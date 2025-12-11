package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12DataFieldRecord;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class X12DataFieldCommunicationsDao extends BaseCommunicationsDao<X12DataFieldRecord> {
    private static final String COLLECTION_NAME = "X12DataField";
    public X12DataFieldCommunicationsDao() { super(X12DataFieldRecord.class, COLLECTION_NAME); }

    public X12DataFieldRecord getX12DataFieldByName(String name) {
        Query<X12DataFieldRecord> query = getQuery();
        query.criteria("name").equal(name);
        return query.get();
    }
}
