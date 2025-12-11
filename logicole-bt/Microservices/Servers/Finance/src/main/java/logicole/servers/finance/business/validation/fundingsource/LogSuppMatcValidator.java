package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FundingSourceManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("logSuppMatcValidator")
public class LogSuppMatcValidator implements IFundingSourceValidation {

    @Inject
    private FundingSourceManager fundingSourceManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();
        List<FundingSource> fundingSources;

        if (fundingSource.subType.equals(EFundingSourceSubType.LOG.displayText)) {
            fundingSources = fundingSourceManager.getActiveFundingSourcesByType(
                    fundingSource.owningOrg.id, fundingSource.type, EFundingSourceSubType.SUPPLEMENTAL);
        } else {
            fundingSources = fundingSourceManager.getActiveFundingSourcesByType(
                    fundingSource.owningOrg.id, fundingSource.type, EFundingSourceSubType.LOG);
        }

        if (fundingSources != null) {
            for (FundingSource item : fundingSources) {
                if (item.sloa == null || fundingSource.sloa == null) {
                    messages.add("Error in comparing Log and Supplemental MATC codes");
                } else if (item.sloa.mainAccountType.equals(fundingSource.sloa.mainAccountType)) {
                    messages.add("Log and Supplemental MATC codes cannot match");
                    break;
                }
            }
        }

        return messages;
    }
}
