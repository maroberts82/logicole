package logicole.common.datamodels.sale.fulfillment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.cart.PriorityCodeRef;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Fulfillment extends PersistedEntity implements IReferencedData {
    public OrderInformationRef orderInformationRef = new OrderInformationRef();
    public String orderLineItemId ;
    public Catalog catalog = new Catalog();
    public String documentNumber;
    public BuyerRef buyerRef;
    public SellerRef sellerRef = new SellerRef();
    public String inventoryOwnerId;
    public String enterpriseProductIdentifier;
    public PackageUnit packageUnit;
    public MonetaryValue unitPrice;
    public Integer quantity;
    public String productDescription;
    public List<FulfillmentHistory> histories = new ArrayList<>();
    public int refHash;
    public PriorityCodeRef priorityCodeRef;
    @BsonIgnore // for PT
    public Date lastUpdatedDate;
    @BsonIgnore
    public boolean isManageFulfillment;

    @Override
    @JsonIgnore
    @BsonIgnore
    public FulfillmentRef getRef() {
        FulfillmentRef ref = new FulfillmentRef();
        ref.id = getId();
        ref.orderId = orderInformationRef.id;
        ref.documentNumber = documentNumber;
        ref.orderLineItemId = orderLineItemId;
        return ref;
    }

}
