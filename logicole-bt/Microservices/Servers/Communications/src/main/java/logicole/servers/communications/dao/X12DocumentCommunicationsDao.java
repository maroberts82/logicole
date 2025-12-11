package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.x12.X12DocumentRecord;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class X12DocumentCommunicationsDao extends BaseCommunicationsDao<X12DocumentRecord> {
    private static final String COLLECTION_NAME = "X12Document";
    public X12DocumentCommunicationsDao() { super(X12DocumentRecord.class, COLLECTION_NAME); }

    public List<X12DocumentRecord> getX12DocumentList() {
        Query<X12DocumentRecord> query = getQuery();

        query.order("documentName");
        return query.asList();
    }

    public X12DocumentRecord getX12DocumentByDocumentName(String documentName) {
        Query<X12DocumentRecord> query = getQuery();
        query.criteria("documentName").equal(documentName);
        return query.get();
    }
}
