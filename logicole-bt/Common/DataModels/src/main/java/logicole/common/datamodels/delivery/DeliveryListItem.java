package logicole.common.datamodels.delivery;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

public class DeliveryListItem {

    public String deliveryListItemIdentifier; // TODO needed?
    public String inventoryRecordId;
    public String itemId;
    public String itemDescription;
    public String location;
    public String itemLocationId;
    public String pickDetailId;
    public String dueOutId;
    public String documentNumber;
    public String fulfillmentRefId;
    public String controlledInventoryItemCode;
    public String hazmatCode;
    public Integer quantityRequested;
    public Integer quantityPicked;
    public MonetaryValue fulfillmentPrice;
    public Integer unitOfFulfillmentQty;
    public String unitOfFulfillment;
    public String lotNumber;
    public MonetaryValue extendedPrice;
    @LcJsonFormatDate
    public Date manufacturerDate;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date revisedExpirationDate;
    public String inventorySystemId;
    public String enterpriseProductIdentifier;
    public String status;

    @BsonIgnore
    public int backOrderQuantity;
    @BsonIgnore
    public int reversedQuantity; // TODO where does this come from?



}
