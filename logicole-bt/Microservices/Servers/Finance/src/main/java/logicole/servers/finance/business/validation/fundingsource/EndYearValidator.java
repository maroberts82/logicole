package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.utils.FinanceCommonUtil;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("endYearValidator")
public class EndYearValidator implements IFundingSourceValidation {

    @Inject
    private FinanceCommonUtil financeCommonUtil;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        String startFy = fundingSource.startFiscalYear;
        String endFy = fundingSource.endFiscalYear;
        String currFy = financeCommonUtil.getCurrentFiscalYear();

        Integer duration = fundingSource.duration;

        if (endFy != null) {
            try {
                int startFyInt = Integer.parseInt(startFy);
                int endFyInt = Integer.parseInt(endFy);
                int currFyInt = Integer.parseInt(currFy);

                if (endFyInt < currFyInt
                        || (startFyInt + duration - 1) != endFyInt) {
                    messages.add("End fiscal year is invalid");
                }
            } catch (NumberFormatException nfe) {
                messages.add("Start or End FY is not a number");
            }
        }

        return messages;
    }

}
