package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.general.util.string.StringUtil;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("wbsFieldPresenceValidator")
public class WbsFieldPresenceValidator implements IFundingSourceValidation {

    static final String FUND_ID = "fundId";
    static final String RESPONSIBLE_COST_CENTER = "responsibleCostCenter";

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(fundingSource.sloa.projectIdentifier)) {
            messages.add("Program group does not exist on WBS record");
        }

        if (StringUtil.isEmptyOrNull(fundingSource.description)) {
            messages.add("Description does not exist on WBS record");
        }

        String fundId = fundingSource.getFinancialSystemField(FUND_ID);
        if (StringUtil.isEmptyOrNull(fundId)) {
            messages.add("Fund Id does not exist on WBS record");
        }

        if (StringUtil.isEmptyOrNull(fundingSource.sloa.functionalArea)) {
            messages.add("Functional Area does not exist on WBS record");
        }


        String responsibleCostCenter = fundingSource.getFinancialSystemField(RESPONSIBLE_COST_CENTER);
        if (StringUtil.isEmptyOrNull(responsibleCostCenter)) {
            messages.add("Responsible Cost center does not exist");
        }

        return messages;
    }
}
