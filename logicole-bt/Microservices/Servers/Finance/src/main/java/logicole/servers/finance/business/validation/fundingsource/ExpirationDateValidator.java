package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("expirationDateValidator")
public class ExpirationDateValidator implements IFundingSourceValidation {

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();

        Date expirationDate = fundingSource.expiredDate;
        Date currentDate = new Date();

        if (expirationDate != null && expirationDate.before(currentDate)) {
            messages.add("Funding is expired");
        }

        return messages;
    }

}
