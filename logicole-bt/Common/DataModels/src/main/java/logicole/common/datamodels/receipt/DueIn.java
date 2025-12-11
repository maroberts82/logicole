package logicole.common.datamodels.receipt;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.delivery.DueOutRef;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.inventory.ReplenishmentRecord;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.cart.PriorityCodeRef;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DueIn extends PersistedEntity  implements IReferencedData {
    public MonetaryValue price;
    public String documentNumber;
    public Integer quantity;
    public Integer orderLineNumber;
    public FundingNodeRef fundingNodeRef;
    public OrderInformationRef orderInformationRef;
    public String orderItemLineId;
    public String createdBy;
    public Date createdDate;
    public BuyerRef buyerRef;
    public SellerRef sellerRef;
    public ReplenishmentRecord replenishmentRecord;
    public Catalog catalog;
    public PriorityCodeRef priorityCodeRef;
    public String callNumber;
    public Integer onHandQuantity;
    public Boolean isDeliveryListProcessed;

    public DueIn() {
    }

    public DueIn(Catalog catalog,
                 String documentNumber,
                 Integer quantity,
                 MonetaryValue price,
                 FundingNodeRef fundingNodeRef,
                 String orderItemLineId,
                 Integer orderLineNumber,
                 OrderInformationRef orderInformationRef,
                 BuyerRef buyerRef,
                 SellerRef sellerRef,
                 ReplenishmentRecord replenishmentRecord,
                 PriorityCodeRef priorityCodeRef,
                 Integer onHandQuantity) {
        this.catalog = catalog;
        this.documentNumber = documentNumber;
        this.quantity = quantity;
        this.price = price;
        this.fundingNodeRef = fundingNodeRef;
        this.orderItemLineId = orderItemLineId;
        this.orderLineNumber = orderLineNumber;
        this.orderInformationRef = orderInformationRef;
        this.buyerRef = buyerRef;
        this.sellerRef = sellerRef;
        this.replenishmentRecord = replenishmentRecord;
        this.priorityCodeRef = priorityCodeRef;
        this.onHandQuantity = onHandQuantity;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public DueinRef getRef() {
        DueinRef ref = new DueinRef();
        ref.id = getId();
        ref.documentNumber = this.documentNumber;
        ref.orderItemLineId = this.orderItemLineId;
        ref.buyerRef = this.buyerRef;
        ref.callNumber = this.callNumber;

        return ref;
    }

}
