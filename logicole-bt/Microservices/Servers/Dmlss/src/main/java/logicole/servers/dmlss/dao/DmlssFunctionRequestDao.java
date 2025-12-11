package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.DmlssFunction;

import javax.enterprise.context.Dependent;

@Dependent
public class DmlssFunctionRequestDao extends BaseDmlssDao<DmlssFunction.Transaction> {
    public DmlssFunctionRequestDao() {
        super(DmlssFunction.Transaction.class, "DmlssFunctionRequest", true);
    }

}
