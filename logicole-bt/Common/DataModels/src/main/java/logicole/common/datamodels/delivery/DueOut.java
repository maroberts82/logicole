package logicole.common.datamodels.delivery;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.inventory.StorageLocationRef;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.cart.PriorityCodeRef;
import logicole.common.datamodels.receipt.DueinRef;
import logicole.common.datamodels.ref.*;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.sale.fulfillment.FulfillmentRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DueOut  extends PersistedEntity implements IReferencedData {

    public String enterpriseProductIdentifier;
    public String productDescription;
    public PackageUnit packageUnit;
    public MonetaryValue unitPrice;
    public Integer dueOutQuantity;
    public Integer queuedForPickQuantity;
    public Integer queuedForDeliveryQuantity;
    public FulfillmentRef fulfillmentRef;
    public DueinRef dueinRef;
    public BuyerRef buyerRef;
    public SellerRef sellerRef;
    public String inventorySystemId; // use ref?
    public Date updatedDate;
    public String updatedBy;
    public Integer backOrderQuantity;
    public String passThroughIndicator;
    public PriorityCodeRef priorityCodeRef;
    public String itemLocationIdentifier;
    public StorageLocationRef locationRef;
    public String documentNumber;
    public String backOrderIndicator;
    public DueinRef customerDueinRef;
    public String unitOfPackaging;
    @BsonIgnore
    public Integer userIssueQuantity;


    @Override
    @JsonIgnore
    @BsonIgnore
    public DueOutRef getRef() {
        DueOutRef ref = new DueOutRef();
        ref.id = getId();
        ref.documentNumber = documentNumber;
        ref.enterpriseProductIdentifier = enterpriseProductIdentifier;
        ref.priorityCodeRef = priorityCodeRef;
        return ref;
    }

}
