package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.utils.FinanceCommonUtil;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("startYearValidator")
public class StartYearValidator implements IFundingSourceValidation {

    @Inject
    private FinanceCommonUtil financeCommonUtil;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        String startFy = fundingSource.startFiscalYear;
        if (startFy == null) {
            messages.add("Start fiscal year is not populated");
        } else {
            String currFy = financeCommonUtil.getCurrentFiscalYear();

            try {
                int startFyInt = Integer.parseInt(startFy);
                int currFyInt = Integer.parseInt(currFy);

                if (startFyInt > currFyInt) {
                    messages.add("Start fiscal year is invalid");
                }
            } catch (NumberFormatException nfe) {
                messages.add("Start fiscal year is not a number");
            }
        }
        return messages;
    }

}
