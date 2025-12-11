package logicole.common.datamodels.ehr.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.MonetaryValue;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseOrderStatusLine {
    public Integer orderLineNumber;
    public String itemId;
    public String packCd;
    public MonetaryValue price;
    public Integer orderQty;
    public Integer acknowledgedQty;
    public Integer shipQty;
    public Integer remainingQty;
    public String orderLineStatus;
    public String orderLineComment;

}
// order line status is one of the following:
//SC –Item Shipped Complete (ASN)
//SP – Item Partially Shipped (ASN)
//IA – Item Accepted
//IC – Item Accepted – Changes Made
//IR – Item Rejected