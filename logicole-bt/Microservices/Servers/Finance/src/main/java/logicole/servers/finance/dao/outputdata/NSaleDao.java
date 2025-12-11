package logicole.servers.finance.dao.outputdata;


import logicole.common.datamodels.finance.output.NSale;
import logicole.servers.finance.dao.BaseFinanceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class NSaleDao extends BaseFinanceDao<NSale> {

    private static final String COLLECTION_NAME = "NSale";
    public NSaleDao() {
        super(NSale.class, COLLECTION_NAME);
    }

}
