package logicole.servers.abi;

import logicole.apis.abi.item.IItemNotesMicroserviceApi;
import logicole.common.datamodels.catalog.CatalogNote;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.item.ItemNotesManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ItemNotesMicroservice extends Microservice implements IItemNotesMicroserviceApi {

    @Inject
    private ItemNotesManager notesManager;

    public ItemNotesMicroservice() {
        super("Item Notes");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = notesManager;
    }

    @Override
    public List<CatalogNote> getNotesByAssociatedRecordId(String associatedRecordId) {
        return notesManager.getNotesByAssociatedRecordId(associatedRecordId);
    }

    @Override
    public CatalogNote addNote(CatalogNote newNote) {
        return notesManager.addNote(newNote);
    }

    @Override
    public Integer deleteNote(CatalogNote newNote) {
        return notesManager.deleteNote(newNote);
    }

    @Override
    public CatalogNote updateNote(CatalogNote newNote) {
        return notesManager.updateNote(newNote);
    }




}

