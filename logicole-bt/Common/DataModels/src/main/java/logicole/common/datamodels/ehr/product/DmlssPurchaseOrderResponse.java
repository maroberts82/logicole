package logicole.common.datamodels.ehr.product;

import logicole.common.general.annotations.LcDmlssFormatDateTime;

import java.util.Date;

public class DmlssPurchaseOrderResponse {
    public String Dodaac;
    public String CustomerAccountId;
    public String PurchaseOrderNumber;
    @LcDmlssFormatDateTime
    public Date OrderDate;
    @LcDmlssFormatDateTime
    public Date ReceivedDate;
    public String ResponseStatus;
}
