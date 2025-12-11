package logicole.common.datamodels.communications.translationrequests;

import logicole.common.datamodels.communications.finance.FinanceObject;
import logicole.common.datamodels.finance.output.Expense;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.order.order.OrderDTO;

public class ExpenseSubmitRequest extends SubmitRequest {
    public Expense expense;
    public FinanceObject financialObject;
    public OrderDTO order;
    public Buyer buyer;
}
