package logicole.servers.finance.dao;


import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class FinanceValidationGroupDao extends BaseFinanceDao<FinanceValidationGroup> {
    private static final String COLLECTION_NAME = "FinanceValidationGroup";

    public FinanceValidationGroupDao() {
        super(FinanceValidationGroup.class, COLLECTION_NAME);
    }


    public FinanceValidationGroup findByName(String validationName) {
        Query<FinanceValidationGroup> query = this.getQuery();

        query.field("name").equal(validationName);

        List<FinanceValidationGroup> list = query.asList();
        FinanceValidationGroup retVal = null;

        if (list.size() ==1) {
            retVal = list.get(0);
        }

        return retVal;
    }
}
