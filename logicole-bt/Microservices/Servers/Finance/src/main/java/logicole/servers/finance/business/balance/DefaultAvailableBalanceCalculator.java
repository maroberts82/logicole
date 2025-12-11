package logicole.servers.finance.business.balance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.response.Balances;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("defaultAvailableBalanceCalculator")
public class DefaultAvailableBalanceCalculator implements IAvailableBalanceCalculator{


    @Override
    public void calculate(MonetaryValue target, Balances balances) {
        balances.total = balances.obligations.add(balances.commitments)
                                .add(balances.nonContractCommitments)
                                .add(balances.surcharges)
                        .subtract(balances.credits.add(balances.rSales));
        if (target != null) {
            if (target.equalZero()) {
                balances.availableBalance = MonetaryValue.ZERO;
            } else {
                balances.availableBalance = target.subtract(balances.total);
            }
        }
    }

}
