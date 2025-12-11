package logicole.common.datamodels.catalog;

import logicole.common.datamodels.abi.item.Item;

import java.util.List;

public class CatalogAddResult {
    public Boolean addedSuccessfully;
    public CatalogItem catalogRecordItem;
    public List<String> validationErrors;
}
