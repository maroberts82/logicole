package logicole.servers.receipt.dao;

import logicole.common.datamodels.receipt.ReceiptDetail;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;

@Dependent
public class ReceiptDetailDao extends BaseReceiptDao<ReceiptDetail> {
    private static final String COLLECTION_NAME = "ReceiptDetail";
    private static final String DUEINREF_ID = "dueinRef.id";

    public ReceiptDetailDao() {
        super(ReceiptDetail.class, COLLECTION_NAME);
    }

    public void saveAttachments(ReceiptDetail receiptDetail) {
        Query<ReceiptDetail> query = this.getQueryForId(receiptDetail.getId());

        UpdateOperations<ReceiptDetail> op = getDatabaseOperation();
        op.set("attachments", receiptDetail.attachments);

        this.update(query, op);
    }

    public ReceiptDetail getReceiptDetailByDueInId(String id) {
        Query<ReceiptDetail> query = getQuery();
        query.field(DUEINREF_ID).equal(id);

        return query.get();
    }

}
