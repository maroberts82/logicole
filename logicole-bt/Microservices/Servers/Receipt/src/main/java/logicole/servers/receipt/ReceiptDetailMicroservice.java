package logicole.servers.receipt;


import logicole.apis.receipt.IReceiptDetailMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.receipt.ReceiptDetail;
import logicole.common.servers.servers.Microservice;
import logicole.servers.receipt.business.ReceiptDetailManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class ReceiptDetailMicroservice extends Microservice implements IReceiptDetailMicroserviceApi {

    @Inject
    private ReceiptDetailManager receiptDetailManager;

    public ReceiptDetailMicroservice() {
        super("ReceiptDetail");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = receiptDetailManager;
    }

    @Override
    public ReceiptDetail createReceiptDetail(ReceiptDetail receiptDetail) {
        return receiptDetailManager.createReceiptDetail(receiptDetail);
    }

    @Override
    public ReceiptDetail updateReceiptDetail(ReceiptDetail receiptDetail) {
        return receiptDetailManager.updateReceiptDetail(receiptDetail);
    }

    @Override
    public ReceiptDetail getReceiptDetailByDueInId(String id) {
        return receiptDetailManager.getReceiptDetailByDueInId(id);
    }

    @Override
    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        return receiptDetailManager.saveAttachment(id, attachmentToSave);
    }

    @Override
    public ReceiptDetail removeAttachment(String id, String fileId) {
        return receiptDetailManager.removeAttachment(id, fileId);
    }

    @Override
    public Integer getMaxUploadSize() {
        return receiptDetailManager.getMaxUploadSize();
    }


    @Override
    public Integer getMaxAttachmentSize() {
        return receiptDetailManager.getMaxAttachmentSize();
    }

    @Override
    public ReceiptDetail saveNote(String id, Note note) {
                return receiptDetailManager.saveNote(id, note);
    }

    @Override
    public ReceiptDetail removeNote(String id, String noteId) {
        return receiptDetailManager.removeNote(id, noteId);
    }

}
