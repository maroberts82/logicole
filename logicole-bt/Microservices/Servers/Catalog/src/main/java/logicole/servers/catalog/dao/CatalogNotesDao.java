package logicole.servers.catalog.dao;

import logicole.common.datamodels.catalog.CatalogNote;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CatalogNotesDao extends BaseCatalogDao<CatalogNote> {
    private static final String COLLECTION_NAME = "CatalogNotes";

    public CatalogNotesDao() { super(CatalogNote.class, COLLECTION_NAME); }

    public List<CatalogNote> getNotesByAssociatedRecordId(String associatedRecordId) {
        Query<CatalogNote> query = getQuery();
        query.criteria("associatedRecordId").equal(associatedRecordId);
        return query.asList();
    }
}

