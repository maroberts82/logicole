package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.order.cart.TransactionPurposeCodeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.Seller;
import logicole.common.datamodels.sale.seller.SellerTypeOrderConfiguration;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderInformation extends PersistedEntity implements IReferencedData {
    public String orderIdentifier;
    public String callNumber;
    public String ecatCallNumber;
    public String contractNumber;
    public String deliveryMethod;
    public String vendorReferenceNumber;
    public Boolean isStandingOrder;
    @LcJsonFormatDate
    public Date delayedDeliveryDate;
    public FundingNodeRef fundingNodeRef;
    public Boolean isNonSubmitOrder;
    public Boolean isEmergencyOrder;
    public Boolean isCreditOrder;
    public Boolean isHoldingOrder;
    public Integer fiscalYear;
    public CurrentUserBtRef createdBy = new CurrentUserBtRef();
    @LcJsonFormatDate
    public Date createdDate;
    public String controlledSubstanceCode;
    public Address shippingAddress = new Address();
    public Buyer buyer = new Buyer();
    public Seller seller = new Seller();
    public int refHash;
    public List<Note> notes;
    public MonetaryValue shippingHandling;
    public List<String> exceptions = new ArrayList<>();
    public TransactionPurposeCodeRef transactionPurposeCodeRef;
    public PurchaseCardRef purchaseCardRef;
    public CommodityCodeRef shippingCommodityCodeRef;
    public FundingNodeRef shippingFundingNodeRef;
    public List<OrderItemRef> orderItemRefs = new ArrayList<>();
    @BsonIgnore
    public SellerTypeOrderConfiguration sellerTypeOrderConfiguration = new SellerTypeOrderConfiguration();

    @Override
    @BsonIgnore
    @JsonIgnore
    public OrderInformationRef getRef() {
        OrderInformationRef orderInformationRef = new OrderInformationRef();
        orderInformationRef.id = getId();
        orderInformationRef.orderIdentifier = orderIdentifier;
        orderInformationRef.callNumber = callNumber;
        orderInformationRef.contractNumber = contractNumber;
        orderInformationRef.buyerRef = buyer.getRef();
        orderInformationRef.sellerRef = seller.getRef();
        orderInformationRef.fundingNodeRef = fundingNodeRef;
        orderInformationRef.purchaseCardRef = purchaseCardRef;
        orderInformationRef.shippingAddress = shippingAddress;
        orderInformationRef.createdBy = createdBy;
        orderInformationRef.datePlaced = createdDate;
        orderInformationRef.totalPrice = getOrderTotal();
        orderInformationRef.orderStatus = getOrderStatus();
        orderInformationRef.isStandingOrder = isStandingOrder;
        orderInformationRef.vendorReferenceNumber = vendorReferenceNumber;
        return orderInformationRef;
    }

    @BsonIgnore
    @JsonIgnore
    public MonetaryValue getOrderTotal() {
        MonetaryValue total = new MonetaryValue(0);
        for (OrderItemRef itemRef : this.orderItemRefs) {
            total = total.add(itemRef.price.multiply(itemRef.requestedQuantity));
            if (Objects.nonNull(itemRef.increasedQuantity)) {
                total = total.add(itemRef.price.multiply(itemRef.increasedQuantity));
            }
            if (Objects.nonNull(itemRef.cancelledQuantity)) {
                total = total.subtract(itemRef.price.multiply(itemRef.cancelledQuantity));
            }
        }
        if (Objects.nonNull(this.shippingHandling)) {
            total = total.add(this.shippingHandling);
        }
        return total;
    }

    @BsonIgnore
    @JsonIgnore
    public String getOrderStatus() {
        List<String> orderStatuses = new ArrayList<>();
        for (OrderItemRef itemRef : this.orderItemRefs) {
            String status = EOrderStatus.UNKNOWN.toString();
            if (itemRef.remainingQuantity > 0) {
                status = EOrderStatus.OPEN.toString();
            } else if (itemRef.remainingQuantity == 0 && itemRef.receivedQuantity > 0) {
                status = EOrderStatus.RECEIVED.toString();
            } else if (itemRef.remainingQuantity == 0 && itemRef.receivedQuantity == 0) {
                status = EOrderStatus.CANCELLED.toString();
            }
            orderStatuses.add(status);
        }
        String orderStatus = EOrderStatus.UNKNOWN.toString();
        if (orderStatuses.contains(EOrderStatus.OPEN.toString())) {
            orderStatus = EOrderStatus.OPEN.toString();
        } else if (orderStatuses.contains(EOrderStatus.RECEIVED.toString())) {
            orderStatus = EOrderStatus.RECEIVED.toString();
        } else if (orderStatus.length() > 0) {
            orderStatus = EOrderStatus.CANCELLED.toString();
        }
        return orderStatus;
    }
}
