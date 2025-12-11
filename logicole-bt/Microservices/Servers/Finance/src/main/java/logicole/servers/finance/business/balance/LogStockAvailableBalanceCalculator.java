package logicole.servers.finance.business.balance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.response.Balances;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("logStockAvailableBalanceCalculator")
public class LogStockAvailableBalanceCalculator implements IAvailableBalanceCalculator{

    @Override
    public void calculate(MonetaryValue target, Balances balances) {
        balances.total = balances.obligations.add(balances.commitments);
        balances.availableBalance = target.subtract(balances.total);
    }
}
