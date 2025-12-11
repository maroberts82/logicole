package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12GroupRecord;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class X12GroupCommunicationsDao extends BaseCommunicationsDao<X12GroupRecord> {
    private static final String COLLECTION_NAME = "X12Group";
    public X12GroupCommunicationsDao() { super(X12GroupRecord.class, COLLECTION_NAME); }

    public List<X12GroupRecord> getX12GroupsByGroupName(String groupName) {
        Query<X12GroupRecord> query = getQuery();
        query.criteria("groupName").equal(groupName);
       query.order("segmentOrGroupIndex");
        return query.asList();
    }
}
