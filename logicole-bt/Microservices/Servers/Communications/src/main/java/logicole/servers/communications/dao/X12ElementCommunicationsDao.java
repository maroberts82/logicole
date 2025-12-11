package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12ElementRecord;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class X12ElementCommunicationsDao extends BaseCommunicationsDao<X12ElementRecord> {
    private static final String COLLECTION_NAME = "X12Element";
    public X12ElementCommunicationsDao() { super(X12ElementRecord.class, COLLECTION_NAME); }

    public X12ElementRecord getX12ElementByName(String name) {
        Query<X12ElementRecord> query = getQuery();
        query.criteria("name").equal(name);
        return query.get();
    }
}
