package logicole.common.datamodels.sale.fulfillment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.abi.ControlledInventoryItemCodeRef;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.delivery.DueOut;


import java.util.Objects;

public class DueOutItemDetailDTO {
    public DueOut dueOut;
    public ControlledInventoryItemCodeRef controlledInventoryItemCodeRef;
    public Boolean isHazardous;
    public String hazardCode;

    public DueOutItemDetailDTO() {}

    @JsonIgnore
    public void setDueOutItemDetailDTO(DueOut dueOut, Item item) {
        this.dueOut = dueOut;
        if (Objects.nonNull(item)) {
            this.controlledInventoryItemCodeRef = item.controlledInventoryItemCodeRef;
            this.isHazardous = item.isHazardous;
            this.hazardCode = item.hazardCode;
        }
    }
}
