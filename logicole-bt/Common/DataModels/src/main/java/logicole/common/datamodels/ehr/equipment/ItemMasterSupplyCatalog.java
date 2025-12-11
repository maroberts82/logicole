package logicole.common.datamodels.ehr.equipment;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collection;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemMasterSupplyCatalog {
    @JsonProperty(required = true)
    public EItemMasterSupplyCatalogType itemCatalogType;
    @JsonProperty(required = true)
    public Collection<ItemMasterSupplyCatalogItem> itemRecords;


}
