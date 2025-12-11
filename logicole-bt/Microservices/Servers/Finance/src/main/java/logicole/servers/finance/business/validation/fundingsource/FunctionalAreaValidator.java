package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FinanceAdminManager;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("functionalAreaValidator")
public class FunctionalAreaValidator implements IFundingSourceValidation {

    @Inject
    private FinanceAdminManager financeAdminManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        String functionalAreaIn = fundingSource.sloa.functionalArea;
        String accountingSystemName = fundingSource.financialSystemRef.name;
        FunctionalArea functionalArea = financeAdminManager.getFunctionalArea(accountingSystemName, functionalAreaIn);
        if (functionalArea == null) {
            messages.add("Functional Area not found or multiple found - " + functionalAreaIn);
        }

        return messages;
    }
}
