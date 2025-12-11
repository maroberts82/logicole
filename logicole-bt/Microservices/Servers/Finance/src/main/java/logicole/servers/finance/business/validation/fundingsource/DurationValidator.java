package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FinanceAdminManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("durationValidator")
public class DurationValidator implements IFundingSourceValidation {

    @Inject
    private FinanceAdminManager financeAdminManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        int duration = fundingSource.duration;

        if (duration < 0) {
            messages.add("Duration is invalid < zero");
        } else {
            String orgId = fundingSource.owningOrg.name;
            String financialSystemId = fundingSource.financialSystemRef.id;
            String mac = fundingSource.sloa.mainAccountCode;
            List<Integer> durations = financeAdminManager.getDurationsBySiteMac(orgId, financialSystemId, mac);
            if (!durations.contains(duration)) {
                messages.add("Invalid Duration");
            }
        }

        return messages;
    }

}
