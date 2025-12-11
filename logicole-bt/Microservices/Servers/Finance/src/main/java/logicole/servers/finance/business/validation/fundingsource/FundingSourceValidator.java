package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.general.util.CdiUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FundingSourceValidator {

    @Inject
    private CdiUtil cdiUtil;

    public static final String VALIDATOR = "validator";

    public String getValidationName(FundingSource fundingSource) {
        String acctSystName = fundingSource.financialSystemRef.name.toLowerCase();
        String type = fundingSource.type.name().toLowerCase();
        String subType = fundingSource.subType.name().toLowerCase();
        return String.join("-",acctSystName,type,subType,VALIDATOR);
    }

    public List<String> validateFundingSource(FundingSource fundingSource, FinanceValidationGroup group) {

        List<String> messages = new ArrayList<>();

        List<IFundingSourceValidation> validators = getValidators(group.validationItems);

        for (IFundingSourceValidation validator: validators) {
            messages.addAll(validator.validate(fundingSource));
        }
        return messages;
    }

    List<IFundingSourceValidation> getValidators(List<FinanceValidationRef> list) {
        List<IFundingSourceValidation> validators = new ArrayList<>();

        for (FinanceValidationRef ref : list) {
            IFundingSourceValidation validator = cdiUtil.getNamedClass(ref.processorName, IFundingSourceValidation.class);
            validators.add(validator);
        }
        return validators;
    }
}
