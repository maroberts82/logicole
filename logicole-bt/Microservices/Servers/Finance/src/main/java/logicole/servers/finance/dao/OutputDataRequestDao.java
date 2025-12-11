package logicole.servers.finance.dao;


import logicole.common.datamodels.finance.output.request.OutputDataRequest;

import javax.enterprise.context.Dependent;

@Dependent
public class OutputDataRequestDao extends BaseFinanceDao<OutputDataRequest> {

    private static final String COLLECTION_NAME = "OutputDataRequest";

    public OutputDataRequestDao() {
        super(OutputDataRequest.class, COLLECTION_NAME);
    }

}
