package logicole.servers.finance.dao.outputdata;


import logicole.common.datamodels.finance.output.Commitment;
import logicole.servers.finance.dao.BaseFinanceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class CommitmentDao extends BaseFinanceDao<Commitment> {

    private static final String COLLECTION_NAME = "Commitment";
    public CommitmentDao() {
        super(Commitment.class, COLLECTION_NAME);
    }

}
