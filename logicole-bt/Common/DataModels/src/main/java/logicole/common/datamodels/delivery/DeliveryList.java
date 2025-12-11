package logicole.common.datamodels.delivery;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.ControlledInventoryItemCodeRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
public class DeliveryList extends PersistedEntity {

    public String name;
    public BuyerRef buyerRef;
    public Boolean isHazardous;
    public Boolean isControlledItem;//items will be grouped by buyer, CII & hazardous
    public String inventorySystemId;
    public String status;
    public String source;
    public String dateString;
    public int sequence;
    public String hazardCode;
    public ControlledInventoryItemCodeRef controlledInventoryItemCodeRef;

    @LcJsonFormatDate
    public Date updateDate;
    public List<DeliveryListItem> deliveryListItems;

    @BsonIgnore
    public String sellerName;

    @BsonIgnore
    public Address shippingAddress;

}

