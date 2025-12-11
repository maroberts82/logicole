package logicole.servers.catalog.business;

import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.catalog.CatalogNote;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.datamodels.catalog.update.FieldChange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.catalog.dao.CatalogDao;
import logicole.servers.catalog.dao.CatalogNotesDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class CatalogNotesManager extends BaseManager {
    @Inject
    private CatalogNotesDao catalogNotesDao;
    @Inject
    private CatalogDao catalogDao;
    @Inject
    private CatalogChangeHistoryManager catalogChangeHistoryManager;
    @Inject
    private StringUtil stringUtil;

    private final String CREATE = "create";
    private final String UPDATE = "update";
    private final String DELETE = "delete";

    public List<CatalogNote> getNotesByAssociatedRecordId(String associatedRecordId) {
        List<CatalogNote> catalogNotes = new ArrayList<>();
        Catalog catalogRecord = catalogDao.findById(associatedRecordId);
        if (!Objects.isNull(catalogRecord)) {
            List<Catalog> catalogSourcingRecordList =
                    catalogDao.getAllRecordsWithCatalogItemIdentifier(catalogRecord.catalogItemIdentifier, catalogRecord.buyerRef.currentNodeRef.id);
            for (Catalog sourcingRecord : catalogSourcingRecordList) {
                catalogNotes.addAll(catalogNotesDao.getNotesByAssociatedRecordId(sourcingRecord.getId()));
            }
        }
        return catalogNotes;
    }

    public CatalogNote addNote(CatalogNote newNote) {
        newNote.noteId =  stringUtil.getUUID();
        newNote.section = "Catalog";
        ChangeHistory changeHistory = getNewChangeHistory(newNote, null, CREATE);
        catalogChangeHistoryManager.addHistory(changeHistory);
        return catalogNotesDao.insert(newNote);
    }

    public Integer deleteNote(CatalogNote noteToDelete) {
        ChangeHistory changeHistory = getNewChangeHistory(noteToDelete, null, DELETE);
        catalogChangeHistoryManager.addHistory(changeHistory);
        catalogNotesDao.delete(noteToDelete);
        return 0;
    }

    public CatalogNote updateNote(CatalogNote updatedNote) {
        CatalogNote previousNote = catalogNotesDao.findById(updatedNote._id.toString());
        ChangeHistory changeHistory = getNewChangeHistory(updatedNote, previousNote, UPDATE);
        catalogChangeHistoryManager.addHistory(changeHistory);
        return catalogNotesDao.update(updatedNote);
    }

    private ChangeHistory getNewChangeHistory(CatalogNote newNote, CatalogNote previousNote, String operation){
        ChangeHistory changeHistory = new ChangeHistory();
        changeHistory.changedRecordId = newNote.associatedRecordId;
        changeHistory.collectionName = "catalog";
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


