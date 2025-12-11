package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemNotesMicroserviceApi;
import logicole.common.datamodels.catalog.CatalogNote;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ItemNotesService extends BaseGatewayService<IItemNotesMicroserviceApi> {

    public ItemNotesService() {
        super("Abi");
    }

    public List<CatalogNote> getNotesByAssociatedRecordId(String associatedRecordId) {
        return microservice.getNotesByAssociatedRecordId(associatedRecordId);
    }

    public CatalogNote addNote(CatalogNote newNote) {
        return microservice.addNote(newNote);
    }

    public Integer deleteNote(CatalogNote newNote) {
        return microservice.deleteNote(newNote);
    }

    public CatalogNote updateNote(CatalogNote newNote) {
        return microservice.updateNote(newNote);
    }

}
