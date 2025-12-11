package logicole.servers.finance.business.balance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.response.Balances;

public interface IAvailableBalanceCalculator {

    void calculate(MonetaryValue target, Balances balances);
}
