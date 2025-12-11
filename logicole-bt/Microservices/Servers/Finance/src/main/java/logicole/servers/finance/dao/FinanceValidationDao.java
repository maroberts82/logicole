package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.validation.FinanceValidation;

import javax.enterprise.context.Dependent;

@Dependent
public class FinanceValidationDao extends BaseFinanceDao<FinanceValidation> {
    private static final String COLLECTION_NAME = "FinanceValidation";

    public FinanceValidationDao() {
        super(FinanceValidation.class, COLLECTION_NAME);
    }


}
