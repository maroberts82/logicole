package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderInformationRef extends ReferenceObject {
    public String orderIdentifier;
    public String callNumber;
    public String contractNumber;
    public SellerRef sellerRef;
    public BuyerRef buyerRef;
    public CurrentUserBtRef createdBy;
    @LcJsonFormatDate
    public Date datePlaced;
    public FundingNodeRef fundingNodeRef;
    public PurchaseCardRef purchaseCardRef;
    public Address shippingAddress;
    public MonetaryValue totalPrice;
    public String orderStatus;
    public Boolean isStandingOrder;
    public String vendorReferenceNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OrderInformationRef that = (OrderInformationRef) o;
        return Objects.equals(orderIdentifier, that.orderIdentifier) && Objects.equals(callNumber, that.callNumber) && Objects.equals(contractNumber, that.contractNumber) && Objects.equals(sellerRef, that.sellerRef) && Objects.equals(buyerRef, that.buyerRef) && Objects.equals(createdBy, that.createdBy) && Objects.equals(datePlaced, that.datePlaced) && Objects.equals(fundingNodeRef, that.fundingNodeRef) && Objects.equals(purchaseCardRef, that.purchaseCardRef) && Objects.equals(shippingAddress, that.shippingAddress) && Objects.equals(totalPrice, that.totalPrice) && Objects.equals(orderStatus, that.orderStatus) && Objects.equals(isStandingOrder, that.isStandingOrder) && Objects.equals(vendorReferenceNumber, that.vendorReferenceNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderIdentifier, callNumber, contractNumber, sellerRef, buyerRef, createdBy, datePlaced, fundingNodeRef, purchaseCardRef, shippingAddress, totalPrice, orderStatus, isStandingOrder, vendorReferenceNumber);
    }
}
