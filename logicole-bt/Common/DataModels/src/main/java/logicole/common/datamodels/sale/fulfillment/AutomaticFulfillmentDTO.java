package logicole.common.datamodels.sale.fulfillment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.BuyerRef;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AutomaticFulfillmentDTO {
    public String enterpriseProductIdentifier;
    public String packageUnitDescription;
    public int backOrderedQuantity;
    public int itemsReceivedQuantity;
    public List<DueOutItemDetailDTO> dueOutReceiptItemAssociation;
    public BuyerRef buyerRef;
    public Address shippingAddress;

    public AutomaticFulfillmentDTO() {}

    @JsonIgnore
    public int getQuantityAvailableForReceipt() {
        int quantityReceived = 0;
        if (this.itemsReceivedQuantity > this.backOrderedQuantity) {
            quantityReceived = itemsReceivedQuantity - backOrderedQuantity;
        } else {
            this.backOrderedQuantity = this.itemsReceivedQuantity;
        }
        return quantityReceived;
    }

    @JsonIgnore
    public void setDueOutItemAssociation(DueOut dueOut, Item item) {
        if (Objects.isNull(dueOutReceiptItemAssociation)) {
            this.dueOutReceiptItemAssociation = new ArrayList<>();
        }
        DueOutItemDetailDTO dueOutItemDetailDTO = new DueOutItemDetailDTO();
        dueOutItemDetailDTO.setDueOutItemDetailDTO(dueOut, item);
        this.dueOutReceiptItemAssociation.add(dueOutItemDetailDTO);
    }

    @JsonIgnore
    public DueOut getFirstDueOut() {
        if (Objects.isNull(dueOutReceiptItemAssociation) || dueOutReceiptItemAssociation.isEmpty()) {
            return null;
        } else {
           return this.dueOutReceiptItemAssociation.get(0).dueOut;
        }
    }

}
