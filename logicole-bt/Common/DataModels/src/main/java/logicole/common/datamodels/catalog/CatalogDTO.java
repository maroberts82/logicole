package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.item.ItemSummary;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogDTO extends Catalog {
    public ItemSummary itemSummary;
    public String source ="Customer";
    public Integer sourceValue = 0;
}

