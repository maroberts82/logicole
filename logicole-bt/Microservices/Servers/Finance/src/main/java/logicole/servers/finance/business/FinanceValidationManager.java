package logicole.servers.finance.business;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.validation.FinanceValidation;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.datamodels.finance.validation.FinanceValidationResponse;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.business.validation.fundingnode.FundingNodeTargetValidator;
import logicole.servers.finance.business.validation.fundingsource.FundingSourceValidator;
import logicole.servers.finance.dao.FinanceValidationDao;
import logicole.servers.finance.dao.FinanceValidationGroupDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FinanceValidationManager extends BaseManager {
    @Inject
    private FinanceValidationDao financeValidationDao;
    @Inject
    private FinanceValidationGroupDao financeValidationGroupDao;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private FundingSourceValidator fundingSourceValidator;
    @Inject
    FundingNodeTargetValidator fundingNodeTargetValidator;

    public FinanceValidationGroup findGroupById(String id) {
        return financeValidationGroupDao.findById(id);
    }

    public List<FinanceValidationGroup> findAllFinanceValidationGroups() {
        List<? extends FinanceValidationGroup> list = financeValidationGroupDao.findAll();
        return (List<FinanceValidationGroup>)list;
    }

    public List<FinanceValidation> findAllFinanceValidation() {
        List<? extends FinanceValidation> list = financeValidationDao.findAll();
        return (List<FinanceValidation>) list;
    }

    public FinanceValidationGroup addFinanceValidationToGroup(String groupId, String validationId) {
        FinanceValidationGroup group = financeValidationGroupDao.findById(groupId);
        FinanceValidation validation = financeValidationDao.findById(validationId);
        FinanceValidationRef ref = (FinanceValidationRef) validation.getRef();
        group.validationItems.add(ref);

        group = financeValidationGroupDao.update(group);
        return group;
    }

    public FinanceValidationGroup removeFinanceValidationToGroup(String groupId, String validationId) {
        FinanceValidationGroup group = financeValidationGroupDao.findById(groupId);

        for (FinanceValidationRef val : group.validationItems) {
            if (val.id.equalsIgnoreCase(validationId)) {
                group.validationItems.remove(val);
                break;
            }
        }

        group = financeValidationGroupDao.update(group);
        return group;
    }

    public FinanceValidationGroup createGroup(FinanceValidationGroup group) {
        if (group.id != null) {
            throw new FatalProcessingException("Item with an id cannot be created");
        }
        FinanceValidationGroup groupDO = objectMapper.getObject(FinanceValidationGroup.class, group);
        return financeValidationGroupDao.insert(groupDO);
    }

    public FinanceValidation createValidation(FinanceValidation item) {
        if (item.id != null) {
            throw new FatalProcessingException("Item with an id cannot be created");
        }
        FinanceValidation itemDO = objectMapper.getObject(FinanceValidation.class, item);
        return financeValidationDao.insert(itemDO);
    }

    public List<String> validateFundingSource(FundingSource fundingSource) {

        String validationName = fundingSourceValidator.getValidationName(fundingSource);
        FinanceValidationGroup group = financeValidationGroupDao.findByName(validationName);

        List<String> messages = new ArrayList<>();

        if (group == null) {
            logger.warn("FundingSource validation name not found - " + validationName);
        } else {
            messages = fundingSourceValidator.validateFundingSource(fundingSource, group);
        }
        return messages;
    }

    public FinanceValidationResponse validateAllFundingNodeTargets(FundingNode fundingNode) {
        FinanceValidationResponse response = new FinanceValidationResponse();
        fundingNodeTargetValidator.validate(fundingNode, response);
        fundingNodeTargetValidator.checkForZeroOutTargets(fundingNode, response);
        return response;
    }
}