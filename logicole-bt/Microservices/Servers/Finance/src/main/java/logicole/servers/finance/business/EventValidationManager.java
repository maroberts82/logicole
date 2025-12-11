package logicole.servers.finance.business;

import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.datamodels.finance.validation.IEventValidator;
import logicole.common.general.exception.FinanceUpdateException;
import logicole.common.general.util.CdiUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.FinanceValidationGroupDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class EventValidationManager extends BaseManager {

    @Inject
    private CdiUtil cdiUtil;
    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private FinanceValidationGroupDao financeValidationGroupDao;
    @Inject
    FinanceProcessingManager financeProcessingManager;

    public List<String> validateEvent(CommonFinanceRequest commonFinanceRequest) {
        List<String> errorMessages = new ArrayList<>();

        for (RequestGroup requestGroup: commonFinanceRequest.requestGroups) {
            FundingParentChild fpc = fundingNodeManager.getFundingNodes(requestGroup.fundingNodeRef.id);
            try {
                for (FinanceItem item : requestGroup.items) {
                    financeProcessingManager.validateFinancialItem(requestGroup, item, fpc, commonFinanceRequest.eventType,
                            commonFinanceRequest.sourceType);
                }
            } catch(FinanceUpdateException fue){
                errorMessages.add(fue.getMessage());
            }
        }
        return errorMessages;
    }

    List<IEventValidator> getEventValidators(String eventGroupId) {
        FinanceValidationGroup validationGroup = financeValidationGroupDao.findById(eventGroupId);
        List<IEventValidator> validators = new ArrayList<>();

        for (FinanceValidationRef ref : validationGroup.validationItems) {
            IEventValidator validator = cdiUtil.getNamedClass(ref.processorName, IEventValidator.class);
            validators.add(validator);
        }

        return validators;
    }
}
