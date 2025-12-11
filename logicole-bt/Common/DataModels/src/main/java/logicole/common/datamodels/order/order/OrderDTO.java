package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.cart.TransactionPurposeCodeRef;
import logicole.common.datamodels.ref.*;
import logicole.common.datamodels.sale.seller.Seller;
import logicole.common.datamodels.sale.seller.SellerLocation;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.sale.seller.SellerTypeOrderConfiguration;
import logicole.common.datamodels.user.CurrentUserBtRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderDTO implements IReferencedData {
    public String id;
    public String orderIdentifier;
    public BuyerRef buyerRef = new BuyerRef();
    public SellerRef sellerRef = new SellerRef();
    public SellerTypeOrderConfiguration sellerTypeOrderConfiguration = new SellerTypeOrderConfiguration();
    public String callNumber;
    public String contractNumber;
    public String vendorReferenceNumber;
    public Date contractExpirationDate;
    public String deliveryMethod;
    public Date delayedDeliveryDate;
    public FundingNodeRef fundingNodeRef;
    public Boolean isNonSubmitOrder;
    public Boolean isEmergencyOrder;
    public Boolean isCreditOrder;
    public Boolean isHoldingOrder;
    public Integer fiscalYear;
    public CurrentUserBtRef createdBy;
    public Date createdDate;
    public Address shippingAddress = new Address();
    public List<Address> shippingAddressList;
    public List<OrderItem> orderItems;
    public Buyer buyer = new Buyer();
    public Seller seller = new Seller();
    public List<Note> notes;
    public MonetaryValue shippingHandling;
    public TransactionPurposeCodeRef transactionPurposeCodeRef;
    public PurchaseCardRef purchaseCardRef;
    public List<PurchaseCardRef> purchaseCards = new ArrayList<>();
    public CommodityCodeRef shippingCommodityCodeRef;
    public FundingNodeRef shippingFundingNodeRef;
    public List<String> exceptions = new ArrayList<>();
    public String controlledSubstanceCode;
    public SellerLocation buyerSellerLocation = new SellerLocation();
    public String organizationSellerAccountNumber;
    public String userSellerAccountNumber;

    @Override
    @JsonIgnore
    @BsonIgnore
    public OrderRef getRef() {
        OrderRef ref = new OrderRef();
        ref.id = id;
        ref.name = buyerRef.name;
        return ref;
    }

    @BsonIgnore
    @JsonIgnore
    public MonetaryValue getOrderTotal() {
        MonetaryValue total = new MonetaryValue(0);
        for (OrderItem item : this.orderItems) {
            total = total.add(item.price.multiply(item.requestedQuantity));
            if (!item.increasedQuantity.equals(null)) {
                total = total.add(item.price.multiply(item.increasedQuantity));
            }
            if (!item.cancelledQuantity.equals(null)) {
                total = total.subtract(item.price.multiply(item.cancelledQuantity));
            }
        }
        if (!this.shippingHandling.equals(null)) {
            total = total.add(this.shippingHandling);
        }
        return total;
    }

    @BsonIgnore
    @JsonIgnore
    public String getOrderStatus() {
        List<String> orderStatuses = new ArrayList<>();
        for (OrderItem item : this.orderItems) {
            String status = EOrderStatus.UNKNOWN.toString();
            if (item.remainingQuantity > 0) {
                status = EOrderStatus.OPEN.toString();
            } else if (item.remainingQuantity == 0 && item.receivedQuantity > 0) {
                status = EOrderStatus.RECEIVED.toString();
            } else if (item.remainingQuantity == 0 && item.receivedQuantity == 0) {
                status = EOrderStatus.CANCELLED.toString();
            }
            orderStatuses.add(status);
        }
        String orderStatus =EOrderStatus.UNKNOWN.toString();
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
