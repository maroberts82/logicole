package logicole.common.datamodels.ehr.product;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.general.constants.DateAndTime;

import java.util.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseOrderStatus {
    public String dodaac;
    public String customerAccountId;
    public String messageIdentifier;
    public String purchaseOrderNumber;
    public String purchaseOrderStatusType;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.FRIENDLY_DATE_TIME_PATTERN)
    public Date orderDate;
    public List<PurchaseOrderStatusLine> orderLineStatuses = new ArrayList<>();

    public PurchaseOrderStatus() {
        this.orderLineStatuses = new ArrayList<>();
    }
}

// Purchase Order Status Type is one of the following:
//A – PO Acknowledgement (All lines)
//C – PO Change (Changed lines only)
//S – Shipment Notice (shipped lines only)