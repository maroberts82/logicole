package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12CodeValueRecord;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class X12CodeValueCommunicationsDao extends BaseCommunicationsDao<X12CodeValueRecord> {
    private static final String COLLECTION_NAME = "X12CodeValue";
    public X12CodeValueCommunicationsDao() { super(X12CodeValueRecord.class, COLLECTION_NAME); }

    public X12CodeValueRecord getX12CodeValueByFieldNameAndCode(String fieldName, String code) {
        Query<X12CodeValueRecord> query = getQuery();
        query.and(
            query.criteria("fieldName").equal(fieldName),
            query.criteria("code").equal(code)
        );
        return query.get();
    }
}
