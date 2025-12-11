package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.general.util.CdiUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FundingNodeValidator {

    @Inject
    private CdiUtil cdiUtil;

    public static final String CHILDVALIDATOR = "fundingchild-validator";
    public static final String VALIDATOR = "fundingnode-validator";

    public String getChildValidationName(FundingNodeChild fundingNode) {

        FundingSourceRef fs = fundingNode.fundingSourceRef;
        String acctSystName = fs.financialSystemRef.name.toLowerCase();
        String type = fs.subType.name().toLowerCase();
        return String.join("-",acctSystName,type,CHILDVALIDATOR);
    }

    public String getValidationName(FundingNode fundingNode) {

        FundingSourceRef fs = fundingNode.fundingSourceRefs.get(0);
        String acctSystName = fs.financialSystemRef.name.toLowerCase();
        String type = fs.subType.name().toLowerCase();
        return String.join("-",acctSystName,type,VALIDATOR);
    }

    public List<String> validateFundingChild(FundingNodeChild child, String parentId, FinanceValidationGroup group) {

        List<String> messages = new ArrayList<>();

        List<IFundingNodeValidation> validators = getValidators(group.validationItems);

        for (IFundingNodeValidation validator: validators) {
            messages.addAll(validator.validate(child, parentId));
        }
        return messages;
    }

    public List<String> validateFundingNode(FundingNode fundingNode, FinanceValidationGroup group) {

        List<String> messages = new ArrayList<>();

        List<IFundingNodeValidation> validators = getValidators(group.validationItems);

        for (IFundingNodeValidation validator: validators) {
            messages.addAll(validator.validate(fundingNode, null));
        }
        return messages;
    }

    List<IFundingNodeValidation> getValidators(List<FinanceValidationRef> list) {
        List<IFundingNodeValidation> validators = new ArrayList<>();

        for (FinanceValidationRef ref : list) {
            IFundingNodeValidation validator = cdiUtil.getNamedClass(ref.processorName, IFundingNodeValidation.class);
            validators.add(validator);
        }
        return validators;
    }
}
