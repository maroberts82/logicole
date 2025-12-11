package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Shipment extends PersistedEntity {
    @LcJsonFormatDate
    public Date shipmentDate;
    public String trackingNumber;
    public String shipperName;
    public String shipFrom;
    public String shipTo;
    public String shipDesc;
    public String shipStatus;
    public String shipType;
    public Integer shipCount;
    public String shipmentDirection;
    public Boolean isHazardous;
    public Boolean requiresSignatureTally;
    public Boolean isRefrigerated;
    public Boolean isFrozen;
    public Boolean isActive;
    public List<ShipmentItem> shipmentItems;
    public List<ShipmentTrackingHistory> trackingHistory;
}
