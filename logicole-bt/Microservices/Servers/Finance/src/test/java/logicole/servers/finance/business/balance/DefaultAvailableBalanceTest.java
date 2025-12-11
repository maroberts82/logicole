package logicole.servers.finance.business.balance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.response.Balances;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DefaultAvailableBalanceTest {

    private IAvailableBalanceCalculator availableBalanceCalculator = new DefaultAvailableBalanceCalculator();

    MonetaryValue target = null;
    Balances balances = null;

    @Before
    public void before() {
        target = new MonetaryValue(1000);
        balances = new Balances();
    }

    @Test
    public void test1() {

        balances.credits = new MonetaryValue(9);
        balances.rSales = new MonetaryValue(3);
        balances.obligations = new MonetaryValue(10);
        balances.commitments = new MonetaryValue(12);
        balances.nonContractCommitments = new MonetaryValue(1);
        balances.surcharges = new MonetaryValue(2);

        MonetaryValue expected = new MonetaryValue(987);

        availableBalanceCalculator.calculate(target, balances);

        Assert.assertTrue(expected.compareTo(balances.availableBalance) == 0);
    }
}
