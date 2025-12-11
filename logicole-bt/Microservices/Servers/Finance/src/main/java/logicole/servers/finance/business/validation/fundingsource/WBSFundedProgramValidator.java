package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.FundingSourceManager;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("wbsFundedProgramValidator")
public class WBSFundedProgramValidator implements IFundingSourceValidation {

    @Inject
    private FundingSourceManager fundingSourceManager;
    @Inject
    private FinanceCommonUtil financeCommonUtil;

    static String ARMY = "ARMY";
    static String FUNDED_PROGRAM = "fundedProgram";
    static String FUND_ID = "fundId";

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();
        String fundedProgram = fundingSource.getFinancialSystemField(FUNDED_PROGRAM);
        String fundId = fundingSource.getFinancialSystemField(FUND_ID);

        if (fundedProgram != null && !ARMY.equalsIgnoreCase(fundedProgram)) {
            String fiscalYear = financeCommonUtil.getCurrentFiscalYear();
            List<FundingSource> fundingSources =
                    fundingSourceManager.getFundingSourceByProgramNameAndFiscalYear(fundedProgram, fiscalYear);

            for (FundingSource fs : fundingSources) {
                String id = fs.getFinancialSystemField(FUND_ID);
                if (!fundId.equals(id)) {
                    messages.add("Fund Id does not match others in Program Group");
                    break;
                }
            }
        }

        return messages;
    }

}
