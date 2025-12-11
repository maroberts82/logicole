package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FundingSourceManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("priorMatcMatchValidator")
public class PriorMatcMatchValidator implements IFundingSourceValidation {

    @Inject
    private FundingSourceManager fundingSourceManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();
        List<FundingSource> fundingSources = fundingSourceManager.getExpiredFundingSourcesByType(
                fundingSource.owningOrg.id, fundingSource.type, fundingSource.subType);

        if (fundingSources != null) {
            FundingSource prior = null;

            for (FundingSource item : fundingSources) {
                if (prior == null || item.expiredDate.after(prior.expiredDate)) {
                    prior = item;
                }
            }

            if (prior != null) {
                if (prior.sloa == null || fundingSource.sloa == null) {
                    messages.add("Error in comparing prior year funding source MATC");
                } else if (!prior.sloa.mainAccountType.equals(fundingSource.sloa.mainAccountType)) {
                    messages.add("Prior year funding source MATC does not match");
                }
            }
        }

        return messages;
    }
}
