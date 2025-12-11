package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ShipmentTrackingHistory {
    public String id;
    @LcJsonFormatDate
    public Date date;
    public String status;
    public String location;
}
