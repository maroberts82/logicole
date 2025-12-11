package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssEhrPurchaseOrderStatusLine {
    // NOTE: these properties are uppercase because the must match the DMLSS database table
    public Integer OrderLineNumber;
    public String ItemId;
    public String PackCd;
    public MonetaryValue Price;
    public Integer OrderQty;
    public Integer AcknowledgedQty;
    public Integer ShipQty;
    public Integer RemainingQty;
    public String OrderLineStatus;
    public String OrderLineComment;
}
