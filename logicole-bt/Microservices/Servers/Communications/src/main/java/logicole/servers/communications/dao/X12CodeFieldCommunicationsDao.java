package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12CodeFieldRecord;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class X12CodeFieldCommunicationsDao extends BaseCommunicationsDao<X12CodeFieldRecord> {
    private static final String COLLECTION_NAME = "X12CodeField";
    public X12CodeFieldCommunicationsDao() { super( X12CodeFieldRecord.class, COLLECTION_NAME); }

    public X12CodeFieldRecord getX12CodeFieldByName(String name) {
        Query<X12CodeFieldRecord> query = getQuery();
        query.criteria("name").equal(name);
        return query.get();
    }
}
