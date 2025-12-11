package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.constants.DateAndTime;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssEhrPurchaseOrderStatus {
    // NOTE: these properties are uppercase because the must match the DMLSS database table
    public String Dodaac;
    public String CustomerAccountId;
    public String MessageIdentifier;
    public String PurchaseOrderNumber;
    public String PurchaseOrderStatusType;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DMLSS_TECH_DATE_TIME_PATTERN)
    public Date OrderDate;
    public List<DmlssEhrPurchaseOrderStatusLine> OrderLineStatuses = new ArrayList<>();
}

// Purchase Order Status Type is one of the following:
//A – PO Acknowledgement (All lines)
//C – PO Change (Changed lines only)
//S – Shipment Notice (shipped lines only)