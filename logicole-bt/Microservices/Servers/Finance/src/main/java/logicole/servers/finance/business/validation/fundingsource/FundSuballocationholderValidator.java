package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.MainAccountTemplate;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FinanceAdminManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("fundSuballocationholderValidator")
public class FundSuballocationholderValidator implements IFundingSourceValidation {

    @Inject
    private FinanceAdminManager financeAdminManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        String code = fundingSource.sloa.mainAccountCode;
        String financialSystem = fundingSource.financialSystemRef.id;
        String fundCode = fundingSource.sloa.fundCode;
        String subAllocationHolder = fundingSource.sloa.subAllocationHolder;

        MainAccountTemplate template = financeAdminManager.getMainAccountCodeTemplate(
                code, financialSystem, fundCode, subAllocationHolder);

        if (template == null) {
            messages.add("Unsupported Fund, cannot resolve Fund Code and Sub Allocation Holder ID");
        }

        return messages;
    }
}
