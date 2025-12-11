package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;

import java.util.List;

public interface IFundingSourceValidation {

    List<String> validate(FundingSource fundingSource);
}
