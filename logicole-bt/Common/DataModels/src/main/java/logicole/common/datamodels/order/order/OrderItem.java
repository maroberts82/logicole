package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.assemblage.AssemblageRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.inventory.ReplenishmentRecord;
import logicole.common.datamodels.order.CatalogPurchase;
import logicole.common.datamodels.order.cart.*;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItem extends PersistedEntity implements IReferencedData {
    public Integer orderLineNumber;
    public MonetaryValue price;
    public MonetaryValue extendedPrice;
    public String documentNumber;
    public String financeDocumentNumber;
    public String externalDocumentNumber;
    public String localContractNumber;
    public Integer requestedQuantity;
    public Integer remainingQuantity;
    public Integer cancelledQuantity;
    public Integer receivedQuantity;
    public Integer increasedQuantity;
    public Boolean isPassThroughItem;
    public Boolean isReplenishmentItem;
    public Boolean isFreeBuyItem;
    public Boolean isHoldingOrder;
    public Boolean isEmergencyOrder;
    public Boolean isNonSubmitOrder;
    public FundingNodeRef fundingNodeRef;
    public CatalogPurchase catalogPurchase;
    public List<ReplenishmentRecord> replenishmentRecords;
    public AdviceCodeRef adviceCodeRef;
    public DemandCodeRef demandCodeRef;
    public SignalCodeRef signalCodeRef;
    public MediaStatusCodeRef mediaStatusCodeRef;
    public RoutingIdentifierCodeRef routingIdentifierCodeRef;
    public String routingIdentifierCode;
    public PriorityCodeRef priorityCodeRef;
    public List<String> exceptions = new ArrayList<>();
    public List<OrderItemHistory> histories = new ArrayList<>();
    public OrderInformationRef orderInformationRef;
    public String specialOptions;
    public NomenclatureRef nomenclatureRef;
    public AssemblageRef assemblageRef;
    public String piinCode;
    public String radioFrequencyIdentification;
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
    public List<PurchasingStatus> purchasingStatuses;
    public String orderReviewStatus;

    @BsonIgnore
    public List<SellerRef> sellers = new ArrayList<>();

    @BsonIgnore
    public String shipmentStatusCode;

    @BsonIgnore
    public String cartItemId;

    @Override
    @JsonIgnore
    @BsonIgnore
    public OrderItemRef getRef() {
        OrderItemRef orderItemRef = new OrderItemRef();
        orderItemRef.id = getId();
        orderItemRef.catalog = catalogPurchase.catalog;
        orderItemRef.price = price;
        orderItemRef.cancelledQuantity = cancelledQuantity;
        orderItemRef.increasedQuantity = increasedQuantity;
        orderItemRef.receivedQuantity = receivedQuantity;
        orderItemRef.remainingQuantity = remainingQuantity;
        orderItemRef.requestedQuantity = requestedQuantity;
        orderItemRef.isFreeBuyItem = isFreeBuyItem;
        return orderItemRef;
    }
}
