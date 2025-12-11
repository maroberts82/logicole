package logicole.servers.finance;


import logicole.apis.finance.IFinanceValidationMicroserviceApi;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.datamodels.finance.validation.FinanceValidation;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationResponse;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.EventValidationManager;
import logicole.servers.finance.business.FinanceValidationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FinanceValidationMicroservice extends Microservice implements IFinanceValidationMicroserviceApi {

    @Inject
    private FinanceValidationManager financeValidationManager;

    @Inject
    private EventValidationManager eventValidationManager;

    public FinanceValidationMicroservice() {
        super("Finance Validation");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = financeValidationManager;
    }

    @Override
    public FinanceValidationGroup findGroupById(String id) {
        return financeValidationManager.findGroupById(id);
    }

    @Override
    public List<FinanceValidationGroup> findAllFinanceValidationGroups() {
        return financeValidationManager.findAllFinanceValidationGroups();
    }

    @Override
    public List<FinanceValidation> findAllFinanceValidation() {
        return financeValidationManager.findAllFinanceValidation();
    }

    @Override
    public FinanceValidationGroup addFinanceValidationToGroup(String groupId, String validationId) {
        return financeValidationManager.addFinanceValidationToGroup(groupId, validationId);
    }

    @Override
    public FinanceValidationGroup removeFinanceValidationToGroup(String groupId, String validationId) {
        return financeValidationManager.removeFinanceValidationToGroup(groupId, validationId);
    }

    @Override
    public FinanceValidationGroup createGroup(FinanceValidationGroup group) {
        return financeValidationManager.createGroup(group);
    }

    @Override
    public FinanceValidation createValidation(FinanceValidation item) {
        return financeValidationManager.createValidation(item);
    }

    @Override
    public List<String> validateRequest(CommonFinanceRequest request) {
        return eventValidationManager.validateEvent(request);
    }

    @Override
    public List<String> validateFundingSource(FundingSource fundingSource) {
        return financeValidationManager.validateFundingSource(fundingSource);
    }

    @Override
    public FinanceValidationResponse validateAllFundingNodeTargets(FundingNode fundingNode) {
        return financeValidationManager.validateAllFundingNodeTargets(fundingNode);
    }

}
