package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.ControlledInventoryItemCodeRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Comparator;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PickDetails implements Comparator<PickDetails> {
    public String pickDetailId;
    public String fulfillmentRefId;
    public String dueoutId;
    public String enterpriseProductIdentifier;
    public String inventoryRecordId;
    public String itemId;
    public String itemDescription;
    public String locationName;
    public String itemLocationId;
    public Integer inPickQty;
    public Integer quantityPicked;
    public Integer discrepancyQty;
    public MonetaryValue fulfillmentPrice;
    // TODO change to PackageUnit (models-> general)
    public Integer unitOfFulfillmentQty;
    public String unitOfFulfillment;
    public String itemStorageId;
    public String lotNumber;
    public EPickListStatus status;
    public String documentNumber;
    public StorageLocationRef locationRef;
    public String buyerName = "";
    public Boolean discrepancy;
    public Boolean isLocked;

    @LcJsonFormatDate
    public Date manufacturerDate;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date revisedExpirationDate;

    @BsonIgnore
    public boolean isHazardous;
    @BsonIgnore
    public String hazardCode;
    @BsonIgnore
    public ControlledInventoryItemCodeRef controlledInventoryItemCodeRef;

    public Boolean isBackOrderRelease;

    @Override
    public int compare(PickDetails o1, PickDetails o2) {
        return o1.locationName.compareTo(o2.locationName);
    }

    public String getLocationId() {
        return locationRef == null ? "" : locationRef.id;
    }
}
