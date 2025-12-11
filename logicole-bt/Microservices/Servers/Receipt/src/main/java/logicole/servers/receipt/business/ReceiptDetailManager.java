package logicole.servers.receipt.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.receipt.ReceiptDetail;
import logicole.common.datamodels.receipt.ReceiptDetailConfig;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.receipt.dao.ConfigurationDao;
import logicole.servers.receipt.dao.ReceiptDetailConfigDao;
import logicole.servers.receipt.dao.ReceiptDetailDao;
import logicole.servers.receipt.util.ReceiptNoteUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;


@ApplicationScoped
public class ReceiptDetailManager extends BaseManager {

    @Inject
    private ReceiptDetailDao receiptDetailDao;

    @Inject
    ReceiptNoteUtil receiptNoteUtil;

    @Inject
    private ConfigurationDao receiptConfigurationDao;

    @Inject
    private ReceiptDetailConfigDao receiptDetailConfigDao;

    public ReceiptDetail getReceiptDetailById(String id) {
        return receiptDetailDao.findById(id);
    }

    public ReceiptDetail createReceiptDetail(ReceiptDetail receiptDetail) {
        return receiptDetailDao.insert(receiptDetail);
    }

    public ReceiptDetail updateReceiptDetail(ReceiptDetail receiptDetail) {
        return receiptDetailDao.update(receiptDetail);
    }

    public ReceiptDetail getReceiptDetailByDueInId(String id) {
        return receiptDetailDao.getReceiptDetailByDueInId(id);
    }

    public ReceiptDetail saveReceiptDetail(ReceiptDetail record) {
        ReceiptDetail receiptDetail = receiptDetailDao.findById(record.getId());
        receiptDetail.dueinRef = record.dueinRef;
        receiptDetail.discrepancies = record.discrepancies;
        return receiptDetail;
    }

    public ReceiptDetail saveNote(String id, Note note) {

        ReceiptDetail retval;

        ReceiptDetail receiptDetail = receiptDetailDao.findById(id);
        if (receiptDetail == null) {
            throw new ApplicationException("Unable to save receiptDetail note. receiptDetail not found.");
        }

        // Add the new Note
        if (receiptDetail.notes == null) {
            receiptDetail.notes = new ArrayList<>();
        }
        receiptNoteUtil.addNewNoteToExistingList(receiptDetail.notes, note);

        // Write DB update
        retval = receiptDetailDao.update(receiptDetail);

        return retval;
    }

    public ReceiptDetail saveNotes(String id, List<Note> notes) {

        ReceiptDetail retval;

        ReceiptDetail receiptDetail = receiptDetailDao.findById(id);
        if (receiptDetail == null) {
            throw new ApplicationException("Unable to save receipt Detail notes. receipt Detail not found.");
        }

        // Add the new Notes
        if (receiptDetail.notes == null) {
            receiptDetail.notes = new ArrayList<>();
        }
        receiptNoteUtil.addMultipleNotesToExistingList(receiptDetail.notes, notes);

        // Write DB update
        retval = receiptDetailDao.update(receiptDetail);

        return retval;
    }

    public Attachment saveAttachment(String id, Attachment attachmentToSave) {

        ReceiptDetail receiptDetail = receiptDetailDao.findById(id);
        if (receiptDetail == null) {
            throw new ApplicationException("Unable to save Receipt Detail attachment info. Receipt Detail not found.");
        }

        boolean attachmentFound = false;
        for (int i = 0; i < receiptDetail.attachments.size(); i++) {
            if (attachmentToSave.fileRef.fileId.equals(receiptDetail.attachments.get(i).fileRef.fileId)) {
                receiptDetail.attachments.set(i, attachmentToSave);
                attachmentFound = true;
                break;
            }
        }
        if (!attachmentFound) {
            receiptDetail.attachments.add(attachmentToSave);
        }

        // Write DB update
        receiptDetailDao.saveAttachments(receiptDetail);

        return attachmentToSave;
    }

    public ReceiptDetail removeNote(String id, String noteId) {

        ReceiptDetail retval;

        ReceiptDetail receiptDetail = receiptDetailDao.findById(id);
        if (receiptDetail == null) {
            throw new ApplicationException("Unable to remove receiptDetail note. receiptDetail not found.");
        }

        if (receiptDetail.notes != null) {
            receiptNoteUtil.removeNoteFromList(receiptDetail.notes, noteId);
            retval = receiptDetailDao.update(receiptDetail);
        } else {
            retval = receiptDetail;
        }

        return retval;
    }

    public ReceiptDetail removeNotes(String id, List<String> noteIds) {

        ReceiptDetail retval;

        ReceiptDetail receiptDetail = receiptDetailDao.findById(id);
        if (receiptDetail == null) {
            throw new ApplicationException("Unable to remove receiptDetail note. receiptDetail not found.");
        }

        if (receiptDetail.notes != null) {
            receiptNoteUtil.removeMultipleNotesFromList(receiptDetail.notes, noteIds);
            retval = receiptDetailDao.update(receiptDetail);
        } else {
            retval = receiptDetail;
        }

        return retval;
    }

    public ReceiptDetail removeAttachment(String id, String fileId) {

        Attachment attachmentToRemove = null;

        ReceiptDetail receiptDetail = receiptDetailDao.findById(id);
        if (receiptDetail == null) {
            throw new ApplicationException(
                    "Unable to remove Receipt Detail attachment info.; Receipt Detail not found.");
        }

        if (receiptDetail.attachments != null) {
            for (Attachment a : receiptDetail.attachments) {
                if (a.fileRef != null && a.fileRef.fileId != null &&
                        a.fileRef.fileId.equals(fileId)) {
                    attachmentToRemove = a;
                    break;
                }
            }
        }

        // If fileId not found, throw ApplicationException (rather than a 500 error downstream from the FileManageR)
        if (attachmentToRemove == null) {
            throw new ApplicationException(
                    String.format("Unable to remove Receipt Details attachment FileId %s not found.", fileId));
        }

        receiptDetail.attachments.remove(attachmentToRemove);

        // Write DB update and return object
        return receiptDetailDao.update(receiptDetail);
    }

    public Integer getMaxUploadSize() {
        ReceiptDetailConfig config = receiptDetailConfigDao.getMaxUploadSize();
        return Integer.valueOf(config.value);
    }

    public Integer getMaxAttachmentSize() {
        Configuration config = receiptConfigurationDao.getMaxAttachmentSize();
        return Integer.valueOf(config.value);
    }

}

