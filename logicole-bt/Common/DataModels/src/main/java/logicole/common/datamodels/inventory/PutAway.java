package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.receipt.ManifestDetail;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class PutAway extends PersistedEntity {
    public SellerRef sellerRef;
    public String   receiptId;
    public String enterpriseProductIdentifier;
    public String inventoryOwnerId;
    public BuyerRef buyerRef;
    public String inventoryRecordId;
    public String itemDescription;
    public String packageUnitDescription;
    public MonetaryValue unitPrice;
    public Integer queuedForPutQty;
    @LcJsonFormatDate
    public Date createdDate;
    public String createdBy;

    public List<ManifestDetail> manifestItems;


}
