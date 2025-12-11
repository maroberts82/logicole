package logicole.common.datamodels.ehr.product;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class EhrPurchaseOrder {
    public String dodaac;
    public String customerAccountId;
    public String purchaseOrderNumber;
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.TECH)
    public Date orderDate;
    public List<EhrPurchaseOrderLine> orderLines = new ArrayList<>();
}
