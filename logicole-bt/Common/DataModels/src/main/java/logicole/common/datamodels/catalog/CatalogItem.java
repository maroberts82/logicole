package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.item.Item;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogItem extends Catalog {
    public Item item;

    public CatalogItem() {
        super();
        item = new Item();
    }
}
