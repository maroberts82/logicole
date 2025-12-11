package logicole.common.datamodels.catalog;

import logicole.common.datamodels.catalog.update.FieldConflict;
import logicole.common.datamodels.catalog.update.FieldUpdate;
import logicole.common.datamodels.abi.item.Item;

import java.util.ArrayList;
import java.util.List;

public class CatalogUpdateResult {
    public Boolean updatedSuccessfully;
    public Integer updatedFieldCount;
    public String errorMessage;
    public List<FieldUpdate> updatedFields = new ArrayList<>();
    public List<FieldConflict> updateConflicts = new ArrayList<>();
    public CatalogItem databaseCatalogItemRecord;
}
