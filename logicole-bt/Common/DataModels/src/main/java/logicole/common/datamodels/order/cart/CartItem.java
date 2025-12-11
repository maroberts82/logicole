package logicole.common.datamodels.order.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.assemblage.AssemblageRef;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.inventory.ReplenishmentRecord;
import logicole.common.datamodels.order.CatalogPurchase;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartItem extends PersistedEntity {
    public BuyerRef buyerRef = new BuyerRef();
    public Integer quantityRequested;
    public Integer quantity;
    public MonetaryValue cartPrice;
    @LcJsonFormatDate
    public Date delayedDeliveryDate;
    public String deliveryType;
    public String specialHandling;
    @LcJsonFormatDate
    public Date addedDate;
    public CurrentUserBtRef addedBy = new CurrentUserBtRef();
    public Boolean isPassThroughItem;
    public Boolean isReplenishmentItem;
    public Boolean isInCart;
    public Boolean isNonSubmitOrder;
    public Boolean isFreeBuyItem;
    public Boolean isHoldingOrder;
    public Boolean isEmergencyOrder;
    public List<ReplenishmentRecord> replenishmentRecords = new ArrayList<>();
    public AdviceCodeRef adviceCodeRef;
    public DemandCodeRef demandCodeRef;
    public SignalCodeRef signalCodeRef;
    public MediaStatusCodeRef mediaStatusCodeRef;
    public RoutingIdentifierCodeRef routingIdentifierCodeRef;
    public String routingIdentifierCode;
    public PriorityCodeRef priorityCodeRef;
    public CurrentUserBtRef assignedUserRef;
    public CatalogPurchase catalogPurchase;
    public String fundingNodeId;
    @LcJsonFormatDate
    public Date shipDate;
    @LcJsonFormatDate
    public Date estimatedReleaseDate;
    @LcJsonFormatDate
    public Date requiredDeliveryDate;
    public String refundCode;
    public String fundCode;
    public String projectCode;
    public DistributionCodeRef distributionCodeRef;
    public String supplementalAddress;
    public DueOut dueOut = new DueOut();
    public String specialOptions;
    public AssemblageRef assemblageRef;
}
