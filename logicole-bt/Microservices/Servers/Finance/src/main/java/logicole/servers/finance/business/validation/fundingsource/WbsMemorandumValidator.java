package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("wbsMemorandumValidator")
public class WbsMemorandumValidator implements IFundingSourceValidation {


    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        EFundingSourceSubType subType = fundingSource.subType;
        if (EFundingSourceSubType.MEMORANDUM.equals(subType)) {
            messages.add("WBS appropriations cannot have a sub type of Memorandum");
        }

        return messages;
    }
}
