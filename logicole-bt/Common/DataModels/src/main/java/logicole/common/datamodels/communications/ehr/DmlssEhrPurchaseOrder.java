package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.constants.DateAndTime;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssEhrPurchaseOrder {
    // NOTE: these properties are uppercase because the must match the DMLSS database table
    public String CustomerAccountId;
    public String Dodaac;
    public String PurchaseOrderNumber;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.FRIENDLY_DATE_TIME_PATTERN)
    public Date OrderDate;
    public List<DmlssEhrPurchaseOrderLine> OrderLines = new ArrayList<>();
}


// order line status is one of the following:
//SC –Item Shipped Complete (ASN)
//SP – Item Partially Shipped (ASN)
//IA – Item Accepted
//IC – Item Accepted – Changes Made
//IR – Item Rejected