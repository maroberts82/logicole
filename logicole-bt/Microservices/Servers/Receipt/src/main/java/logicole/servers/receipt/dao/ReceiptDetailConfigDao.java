package logicole.servers.receipt.dao;

import logicole.common.datamodels.receipt.ReceiptDetailConfig;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ReceiptDetailConfigDao extends BaseReceiptDao<ReceiptDetailConfig> {
    private static final String COLLECTION_NAME = "ReceiptDetailConfig";

    public ReceiptDetailConfigDao() {
        super(ReceiptDetailConfig.class, COLLECTION_NAME);
    }

    public ReceiptDetailConfig getMaxUploadSize() {
        Query<ReceiptDetailConfig> query = this.getQuery();
        query.field("property").equal("maxFileUploadSizeInBytes");
        return query.get();
    }

    public ReceiptDetailConfig getMaxAttachmentSize() {
        Query<ReceiptDetailConfig> query = this.getQuery();
        query.field("property").equal("maxAttachmentSizeInBytes");
        return query.get();
    }

    public ReceiptDetailConfig getDocumentTypes() {
        Query<ReceiptDetailConfig> query = this.getQuery();
        query.field("property").equal("documentType");
        return query.get();
     }

}
