package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FinanceAdminManager;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("mainAccountCodeValidator")
public class MainAccountCodeValidator implements IFundingSourceValidation {

    @Inject
    private FinanceAdminManager financeAdminManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        String code = fundingSource.sloa.mainAccountCode;
        MainAccountCode mainAccountCode = financeAdminManager.getMainAccountByCode(code);
        if (mainAccountCode == null) {
            messages.add("Main account code not found or multiple found - " + code);
        }

        return messages;
    }
}
