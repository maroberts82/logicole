package logicole.servers.finance.dao.outputdata;


import logicole.common.datamodels.finance.output.Credit;
import logicole.servers.finance.dao.BaseFinanceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class CreditDao extends BaseFinanceDao<Credit> {

    private static final String COLLECTION_NAME = "Credit";
    public CreditDao() {
        super(Credit.class, COLLECTION_NAME);
    }

}
