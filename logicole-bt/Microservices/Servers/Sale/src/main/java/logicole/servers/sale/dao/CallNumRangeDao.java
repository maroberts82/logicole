package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.CallNumRange;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class CallNumRangeDao extends BaseSaleDao<CallNumRange> {

    private static final String COLLECTION_NAME = "CallNumRange";

    public CallNumRangeDao() {
        super(CallNumRange.class, COLLECTION_NAME);
    }

    public CallNumRange findByCallNumber(String callNumber) {
        Query<CallNumRange> query = getQuery();
        query.field("callNumber").equal(callNumber);
        return query.get();
    }

    public CallNumRange findBySequenceNumber(Integer sequenceNumber) {
        Query<CallNumRange> query = getQuery();
        query.field("sequenceNumber").equal(sequenceNumber);
        return query.get();
    }
}
