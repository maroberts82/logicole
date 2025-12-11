package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.catalog.update.FieldConflict;
import logicole.common.datamodels.catalog.update.FieldUpdate;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemUpdateResult {
    public Boolean updatedSuccessfully;
    public Integer updatedFieldCount;
    public String errorMessage;
    public List<FieldUpdate> updatedFields = new ArrayList<>();
    public List<FieldConflict> updateConflicts = new ArrayList<>();
    public Item databaseItem;
}
