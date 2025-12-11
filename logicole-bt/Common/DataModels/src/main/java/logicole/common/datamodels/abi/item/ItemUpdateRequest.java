package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemUpdateRequest {
    public Item initialItem;
    public Item updatedItem;
}
