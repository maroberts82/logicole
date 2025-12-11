package logicole.common.datamodels.ehr.product;

import logicole.common.general.annotations.LcDmlssFormatDateTime;

import java.util.Date;

public class PurchaseOrderResponse {
    public String dodaac;
    public String customerAccountId;
    public String purchaseOrderNumber;
    @LcDmlssFormatDateTime
    public Date orderDate;
    @LcDmlssFormatDateTime
    public Date receivedDate;
    public String responseStatus;
}
