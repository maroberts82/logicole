package logicole.servers.finance.dao.outputdata;


import logicole.common.datamodels.finance.output.Expense;
import logicole.servers.finance.dao.BaseFinanceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ExpenseDao extends BaseFinanceDao<Expense> {

    private static final String COLLECTION_NAME = "Expense";
    public ExpenseDao() {
        super(Expense.class, COLLECTION_NAME);
    }

}
