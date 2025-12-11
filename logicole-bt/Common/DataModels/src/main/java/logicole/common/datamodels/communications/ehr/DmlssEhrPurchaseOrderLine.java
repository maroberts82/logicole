package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssEhrPurchaseOrderLine {
    // NOTE: these properties are uppercase because the must match the DMLSS database table
    public String ItemId;
    public String PackCd;
    public Integer OrderLineNumber;
    public Integer OrderQty;
}
