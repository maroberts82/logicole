package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.DmlssServerFunction;

import javax.enterprise.context.Dependent;

@Dependent
public class DmlssServerFunctionRequestDao extends BaseDmlssDao<DmlssServerFunction.Transaction> {
    public DmlssServerFunctionRequestDao() {
        super(DmlssServerFunction.Transaction.class, "DmlssServerFunctionRequest", true);
    }

}
