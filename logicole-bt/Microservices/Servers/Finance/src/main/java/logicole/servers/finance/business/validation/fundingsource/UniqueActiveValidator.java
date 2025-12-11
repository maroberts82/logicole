package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FundingSourceManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("uniqueActiveValidator")
public class UniqueActiveValidator implements IFundingSourceValidation {

    @Inject
    private FundingSourceManager fundingSourceManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();
        List<FundingSource> fundingSources = fundingSourceManager.getActiveFundingSourcesByType(
                fundingSource.owningOrg.id, fundingSource.type, fundingSource.subType);

        if (fundingSources != null) {
            for (FundingSource item : fundingSources) {
                if (item.startFiscalYear.equals(fundingSource.startFiscalYear) &&
                        item.endFiscalYear.equals(fundingSource.endFiscalYear)) {
                    messages.add("More than one active funding source not allowed");
                } else {
                    messages.add("Prior year funding source is still active");
                }
            }
        }

        return messages;
    }
}
