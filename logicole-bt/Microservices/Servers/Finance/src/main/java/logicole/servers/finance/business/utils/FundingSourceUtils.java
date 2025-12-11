package logicole.servers.finance.business.utils;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.servers.finance.dao.FundingSourceDao;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class FundingSourceUtils {

    private static final String ARMY = "ARMY";

    @Inject
    FundingSourceDao fundingSourceDao;

    public boolean isFundedProgram(FundingSource fundingSource) {
        Objects.requireNonNull(fundingSource, "Funding Source is required.");

        return StringUtils.isNotBlank(fundingSource.association) && !ARMY.equalsIgnoreCase(fundingSource.association);
    }

    public boolean isFundedProgram(FundingSourceRef fundingSourceRef) {
        Objects.requireNonNull(fundingSourceRef, "Funding Source Ref is required.");

        return StringUtils.isNotBlank(fundingSourceRef.association) && !ARMY.equalsIgnoreCase(fundingSourceRef.association);
    }

    public List<FundingSource> checkIsDuplicate(FundingSource fundingSource) {
        // TODO, add property to FinancialSystem Collection to determine Financial System
        if ("VA-FMS".equals(fundingSource.financialSystemRef.name)) {
            return fundingSourceDao.getMatchingForVA(fundingSource);
        } else {
            return fundingSourceDao.getMatching(fundingSource);
        }
    }

}
