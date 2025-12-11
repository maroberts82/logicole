package logicole.servers.finance.dao.outputdata;


import logicole.common.datamodels.finance.output.RSale;
import logicole.servers.finance.dao.BaseFinanceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RSaleDao extends BaseFinanceDao<RSale> {

    private static final String COLLECTION_NAME = "RSale";
    public RSaleDao() {
        super(RSale.class, COLLECTION_NAME);
    }

}
