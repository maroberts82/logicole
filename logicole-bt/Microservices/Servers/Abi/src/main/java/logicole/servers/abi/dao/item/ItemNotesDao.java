package logicole.servers.abi.dao.item;

import logicole.common.datamodels.catalog.CatalogNote;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ItemNotesDao extends BaseAbiDao<CatalogNote> {
    private static final String COLLECTION_NAME = "ItemNotes";

    public ItemNotesDao() { super(CatalogNote.class, COLLECTION_NAME); }

    public List<CatalogNote> getNotesByAssociatedRecordId(String associatedRecordId) {
        Query<CatalogNote> query = getQuery();
        query.criteria("associatedRecordId").equal(associatedRecordId);
        return query.asList();
    }
}

