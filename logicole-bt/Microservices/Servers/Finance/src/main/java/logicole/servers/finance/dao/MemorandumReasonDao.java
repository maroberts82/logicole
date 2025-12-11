package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.MemorandumReason;

import javax.enterprise.context.Dependent;

@Dependent
public class MemorandumReasonDao extends BaseFinanceDao<MemorandumReason> {

    private static final String COLLECTION_NAME = "MemorandumReason";
    public MemorandumReasonDao() {
        super(MemorandumReason.class, COLLECTION_NAME);
    }

}
