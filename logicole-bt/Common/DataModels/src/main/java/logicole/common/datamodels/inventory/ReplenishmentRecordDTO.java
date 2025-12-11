package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.receipt.DueinRef;
import logicole.common.datamodels.sale.seller.SellerRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReplenishmentRecordDTO {

    public String inventoryRecordId;
    public String enterpriseProductIdentifier;
    public StorageLocationRef locationRef;
    public BuyerRef buyerRef;
    public SellerRef sellerRef;
    public InventorySystemRef inventorySystemRef;
    public String itemLocationIdentifier;
    public Integer replenishmentQuantity;
    public String itemDescription;
    public MonetaryValue unitPrice;
    public PackageUnit packaging;
    public String documentNumber;
    public String backOrderIndicator;
    public DueinRef customerDueinRef;
    public String unitOfPackaging;
}
