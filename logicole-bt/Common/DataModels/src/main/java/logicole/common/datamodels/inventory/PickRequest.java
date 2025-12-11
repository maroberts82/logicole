package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.sale.fulfillment.FulfillmentRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PickRequest extends PersistedEntity {
    public FulfillmentRef fulfillmentRef;
    public SellerRef sellerRef;
    public String enterpriseProductIdentifier;
    public String dueoutId;
    public InventorySystemRef inventorySystemRef;
    public BuyerRef buyerRef;
    public String inventoryRecordId;
    public String itemDescription;
    public String packageUnitDescription;
    public MonetaryValue unitPrice;
    public Integer queuedForPickQty;
    @LcJsonFormatDate
    public Date createdDate;
    public String createdBy;
    public String documentNumber;
    public Boolean isBackOrderRelease;
}
