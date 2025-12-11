package logicole.servers.finance;

import logicole.apis.finance.IFinanceRolloverMicroserviceApi;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.rollover.FinanceRolloverManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class FinanceRolloverMicroservice extends Microservice implements IFinanceRolloverMicroserviceApi {

    @Inject
    private FinanceRolloverManager financeRolloverManager;

    public FinanceRolloverMicroservice() {
        super("Finance Rollover");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = financeRolloverManager;
    }

    @Override
    public void rolloverOrg(String orgId) {
        financeRolloverManager.rolloverOrg(orgId);
    }
}
