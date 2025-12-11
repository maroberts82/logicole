package logicole.servers.finance.dao;


import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FunctionalAreaDao extends BaseFinanceDao<FunctionalArea> {
    private static final String COLLECTION_NAME = "FunctionalArea";

    public FunctionalAreaDao() {
        super(FunctionalArea.class, COLLECTION_NAME);
    }

    public List<FunctionalArea> findByFinancialSystem(String financialSystemName) {
        Query<FunctionalArea> query = getQuery();
        query.field("financialSystem").equal(financialSystemName);

        return query.asList();
    }

    public List<FunctionalArea> findByFinancialSystemFunctionalArea(String accountingSystemName, String functionalAreaIn) {
        Query<FunctionalArea> query = getQuery();
        query.field("financialSystem").equal(accountingSystemName);
        query.field("name").equal(functionalAreaIn);

        List<? extends  FunctionalArea> list = query.asList();

        return (List<FunctionalArea>) list;
    }

    public FunctionalArea getFunctionalAreaByname(String name) throws ApplicationException {
        FunctionalArea retVal = null;
        if (name != null) {
            Query<FunctionalArea> query = getQuery();
            query.and(query.criteria("name").exists(),
                    query.criteria("name").equal(name));

            List<FunctionalArea> functionalAreaList = query.asList();
            if(functionalAreaList == null || functionalAreaList.size()> 1){
                throw  new ApplicationException("No rows or too many rows");
            }
            retVal = functionalAreaList.get(0);
        }
        return retVal;
    }
}
