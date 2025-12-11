package logicole.servers.abi.business.item;

import logicole.common.datamodels.catalog.CatalogNote;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.datamodels.catalog.update.FieldChange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.item.ItemNotesDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ItemNotesManager extends BaseManager {
    @Inject
    private ItemNotesDao itemNotesDao;
    @Inject
    private ItemChangeHistoryManager itemChangeHistoryManager;
    @Inject
    private StringUtil stringUtil;

    private final String CREATE = "create";
    private final String UPDATE = "update";
    private final String DELETE = "delete";

    public List<CatalogNote> getNotesByAssociatedRecordId(String associatedRecordId) {
        return itemNotesDao.getNotesByAssociatedRecordId(associatedRecordId);
    }

    public CatalogNote addNote(CatalogNote newNote) {
        newNote.noteId =  stringUtil.getUUID();
        newNote.section = "Item";
        ChangeHistory changeHistory = getNewChangeHistory(newNote, null, CREATE);
        itemChangeHistoryManager.addHistory(changeHistory);
        return itemNotesDao.insert(newNote);
    }

    public Integer deleteNote(CatalogNote noteToDelete) {
        ChangeHistory changeHistory = getNewChangeHistory(noteToDelete, null, DELETE);
        itemChangeHistoryManager.addHistory(changeHistory);
        itemNotesDao.delete(noteToDelete);
        return 0;
    }

    public CatalogNote updateNote(CatalogNote updatedNote) {
        CatalogNote previousNote = itemNotesDao.findById(updatedNote._id.toString());
        ChangeHistory changeHistory = getNewChangeHistory(updatedNote, previousNote, UPDATE);
        itemChangeHistoryManager.addHistory(changeHistory);
        return itemNotesDao.update(updatedNote);
    }

    private ChangeHistory getNewChangeHistory(CatalogNote newNote, CatalogNote previousNote, String operation){
        ChangeHistory changeHistory = new ChangeHistory();
        changeHistory.changedRecordId = newNote.associatedRecordId;
        changeHistory.collectionName = "item";
        changeHistory.changedBy = getCurrentUser();
        changeHistory.operation = operation;
        changeHistory.fieldChanges = new ArrayList<FieldChange>();

        FieldChange fieldChange = new FieldChange();
        fieldChange.fieldName = "note";
        fieldChange.fieldType = "string";
        switch (operation){
            case "create":
                fieldChange.initialValue = "";
                fieldChange.updatedValue = newNote.noteText;
                break;
            case "update":
                fieldChange.initialValue = previousNote.noteText;
                fieldChange.updatedValue = newNote.noteText;
                break;
            case "delete":
                fieldChange.initialValue = newNote.noteText;
                fieldChange.updatedValue = "";
                break;
            default:
                break;
        }
        changeHistory.fieldChanges.add(fieldChange);

        return changeHistory;
    }
}


