package logicole.common.datamodels.finance.response;

import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.order.buyer.BuyerRef;

public class  ResponseItem {
    public FinanceItem item;
    public BuyerRef buyerRef;
    public FinanceOutput financeOutput;
    public String errorMessage;
}
