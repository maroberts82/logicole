package logicole.common.datamodels.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.assemblage.AssemblageRef;
import logicole.common.datamodels.catalog.Catalog;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogPurchase {
    public Catalog catalog;
    public Item item;
    public AssemblageRef assemblageRef;
    public Integer orderQuantity; // for PT only
    public String text; // for PT only
    public String assemblageItemId; // for PT only
}
