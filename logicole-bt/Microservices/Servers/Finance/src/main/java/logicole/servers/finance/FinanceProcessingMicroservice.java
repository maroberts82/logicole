package logicole.servers.finance;

import logicole.apis.finance.IFinanceProcessingMicroserviceApi;
import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.output.request.OutputDataRequest;
import logicole.common.datamodels.finance.request.RequestGroupProcessing;
import logicole.common.datamodels.finance.response.CommonFinanceResponse;
import logicole.common.datamodels.finance.response.ResponseGroup;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.FinanceProcessingManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FinanceProcessingMicroservice extends Microservice implements IFinanceProcessingMicroserviceApi {

    @Inject
    private FinanceProcessingManager financeProcessingManager;

    public FinanceProcessingMicroservice() {
        super("Finance Processing Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = financeProcessingManager;
    }

    public CommonFinanceResponse processRequestGroup(RequestGroupProcessing requestGroupProcessing) {
        return financeProcessingManager.processRequestGroup(requestGroupProcessing);
    }

    @Override
    public List<FundingNodeRef> checkForNegativeFundsNotification(List<ResponseGroup> responseGroups) {
        return financeProcessingManager.checkForNegativeFundsNotification(responseGroups);
    }

    @Override
    public List<FinanceDecision> getAllFinanceDecisionData() {
        return financeProcessingManager.getAllFinanceDecisionData();
    }

    @Override
    public void insertOutputDataRequest(OutputDataRequest outputDataRequest) {
        financeProcessingManager.insertOutputDataRequest(outputDataRequest);
    }

}
