package logicole.common.datamodels.finance.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.organization.OrganizationRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;


import java.util.List;

public class RequestGroup {

    public FundingNodeRef fundingNodeRef; //required
    public OrganizationRef currentNodeRef; //required
    public BuyerRef buyerRef;
    public List<FinanceItem> items; //required
    public OrderInformationRef orderInformationRef;
    public PurchaseCardRef purchaseCardRef;
    public boolean throwExceptionOnError = true;
    public boolean overrideFundsAvailabilityCheck = false;

    @JsonIgnore
    @BsonIgnore
    public MonetaryValue getTotal() {
        MonetaryValue total = new MonetaryValue();
        for (FinanceItem item: items) {
            if (item.isReversal) {
                total = total.subtract(item.getCost());
            } else {
                total = total.add(item.getCost());
            }
        }
        return total;
    }
}
