package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12DataFieldReferenceRecord;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class X12DataFieldReferenceCommunicationsDao extends BaseCommunicationsDao<X12DataFieldReferenceRecord> {
    private static final String COLLECTION_NAME = "X12DataFieldReference";
    public X12DataFieldReferenceCommunicationsDao() { super(X12DataFieldReferenceRecord.class, COLLECTION_NAME); }

    public List<X12DataFieldReferenceRecord> getReferencesByParentName(String parentName) {
        Query<X12DataFieldReferenceRecord> query = getQuery();
        query.criteria("parentName").equal(parentName);
        query.criteria("referenceType").equal("Data");

        query.order("fieldIndex");
        return query.asList();
    }

    public List<X12DataFieldReferenceRecord> getReferencesByDataReferenceName(String dataRefName) {
        Query<X12DataFieldReferenceRecord> query = getQuery();
        query.criteria("dataReferenceName").equal(dataRefName);

        // TODO: uncomment once sorting is working...
//        query.order("fieldIndex");
        return query.asList();
    }

}
