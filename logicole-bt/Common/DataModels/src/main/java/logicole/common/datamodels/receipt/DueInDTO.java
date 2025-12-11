package logicole.common.datamodels.receipt;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.Restriction;
import logicole.common.datamodels.abi.item.ItemSummary;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.sale.seller.SellerRef;

import java.util.*;


public class DueInDTO {
    public String id;
    public MonetaryValue price;
    public Date createdDate;
    public String documentNumber;
    public Integer quantity;
    public Integer orderLineNumber;
    public FundingNodeRef fundingNodeRef;
    public Catalog catalog;
    public OrderInformationRef orderInformationRef;
    public String orderItemLineId;
    public BuyerRef buyerRef;
    public SellerRef sellerRef;
    public ReplenishmentRecord replenishmentRecord;
    public List<StorageLocationRef> inventoryLocationRefList;
    public List<Stratification> stratificationList;
    public String callNumber;
    public List<EDueInProcessStatus> processStatusList;
    public Boolean isRestricted;
    public ItemSummary itemSummary;
    public List<Restriction> restrictionList;
    public Integer dueoutQuantity;
    public Boolean isDeliveryListProcessed;

    public DueInDTO() {}
    public DueInDTO(DueIn dueIn) {
        this.id = dueIn.getId();
        this.price = dueIn.price;
        this.createdDate = dueIn.createdDate;
        this.documentNumber = dueIn.documentNumber;
        this.quantity = dueIn.quantity;
        this.orderLineNumber = dueIn.orderLineNumber;
        this.fundingNodeRef = dueIn.fundingNodeRef;
        this.orderInformationRef = dueIn.orderInformationRef;
        this.orderItemLineId = dueIn.orderItemLineId;
        this.buyerRef = dueIn.buyerRef;
        this.sellerRef = dueIn.sellerRef;
        this.replenishmentRecord = dueIn.replenishmentRecord;
        this.catalog = dueIn.catalog;
        this.inventoryLocationRefList = new ArrayList<>();
        this.stratificationList = new ArrayList<>();
        this.callNumber = dueIn.callNumber;
        this.processStatusList = new ArrayList<>();
        this.isRestricted = false;
        this.isDeliveryListProcessed = dueIn.isDeliveryListProcessed;
    }
}
