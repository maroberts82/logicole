package logicole.servers.finance.business.balance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.general.util.CdiUtil;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@RunWith(MockitoJUnitRunner.class)
public class ProcessingBalanceFactoryTest {

    @Mock
    private CdiUtil cdiUtil;
    @Spy
    @InjectMocks
    private ProcessingBalanceFactory factory;

    @Mock
    private FinanceCommonUtil financeCommonUtil;

    private ProcessingBalance processingBalance;
    private FundingNode fundingNode;


    @Before
    public void setup() {
        fundingNode = new FundingNode();
        fundingNode.balances = new Balances();
        processingBalance = new ProcessingBalance();
        processingBalance.fundingNode = fundingNode;
    }

    @Test
    public void getProcessingBalances() {
        List<FundingNode> fundingNodes = new ArrayList<>();
        fundingNodes.add(fundingNode);

        doReturn(processingBalance).when(factory).getProcessingBalance(any(FundingNode.class));

        factory.getProcessingBalances(fundingNodes);

        verify(factory).getProcessingBalance(any(FundingNode.class));
    }

    @Test
    public void getProcessBalance() {
        fundingNode.target = new MonetaryValue(1);
        String currentFiscalYear = "2019";
        long days = 100;
        BigDecimal consumptionRate = new BigDecimal(10.0);
        Date exhaustionDate = new Date();
        fundingNode.fiscalYear = "2019";
        fundingNode.children = new ArrayList<>();
        FundingNodeChild child = new FundingNodeChild();
        child.target = new MonetaryValue(1);
        fundingNode.children.add(child);

        doReturn(currentFiscalYear).when(financeCommonUtil).getCurrentFiscalYear();
        doReturn(days).when(factory).getDaysSinceFyStart(any(int.class));
        doReturn(consumptionRate).when(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class) );
        doReturn(exhaustionDate).when(factory).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class) );
        doNothing().when(factory).getChildren(any(ProcessingBalance.class));

        factory.getProcessingBalance(fundingNode);

        verify(financeCommonUtil).getCurrentFiscalYear();
        verify(factory).getDaysSinceFyStart(any(int.class));
        verify(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class));
        verify(factory).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class));
        verify(factory).getChildren(any(ProcessingBalance.class));
    }

    @Test
    public void getProcessBalance_NullTarget() {
        fundingNode.target = null;
        fundingNode.fiscalYear = "2019";

        factory.getProcessingBalance(fundingNode);

        verify(financeCommonUtil, times(0)).getCurrentFiscalYear();
        verify(factory, times(0)).getDaysSinceFyStart(any(int.class));
        verify(factory, times(0)).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class));
        verify(factory, times(0)).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class));
        verify(factory).getChildren(any(ProcessingBalance.class));
    }

    @Test
    public void getProcessBalance_NullChildTarget() {
        fundingNode.target = new MonetaryValue(1);
        String currentFiscalYear = "2019";
        long days = 100;
        BigDecimal consumptionRate = new BigDecimal(10.0);
        Date exhaustionDate = new Date();
        fundingNode.fiscalYear = "2019";
        fundingNode.children = new ArrayList<>();
        FundingNodeChild child = new FundingNodeChild();
        child.target = null;
        fundingNode.children.add(child);

        doReturn(currentFiscalYear).when(financeCommonUtil).getCurrentFiscalYear();
        doReturn(days).when(factory).getDaysSinceFyStart(any(int.class));
        doReturn(consumptionRate).when(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class) );
        doReturn(exhaustionDate).when(factory).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class) );
        doNothing().when(factory).getChildren(any(ProcessingBalance.class));

        factory.getProcessingBalance(fundingNode);

        verify(financeCommonUtil).getCurrentFiscalYear();
        verify(factory).getDaysSinceFyStart(any(int.class));
        verify(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class));
        verify(factory).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class));
        verify(factory).getChildren(any(ProcessingBalance.class));
    }

    @Test
    public void getProcessBalance_NotCurrentFiscalYear() {
        fundingNode.target = new MonetaryValue(1);
        String currentFiscalYear = "2019";
        BigDecimal consumptionRate = new BigDecimal(10.0);
        Date exhaustionDate = new Date();
        fundingNode.fiscalYear = "2018";
        fundingNode.children = new ArrayList<>();
        FundingNodeChild child = new FundingNodeChild();
        child.target = new MonetaryValue(0);
        fundingNode.children.add(child);

        doReturn(currentFiscalYear).when(financeCommonUtil).getCurrentFiscalYear();
        doReturn(consumptionRate).when(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class) );
        doReturn(exhaustionDate).when(factory).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class) );
        doNothing().when(factory).getChildren(any(ProcessingBalance.class));

        factory.getProcessingBalance(fundingNode);

        verify(financeCommonUtil).getCurrentFiscalYear();
        verify(factory, times(0)).getDaysSinceFyStart(any(int.class));
        verify(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class));
        verify(factory).calculateExhaustionDate(any(MonetaryValue.class),any(BigDecimal.class), any(Date.class));
        verify(factory).getChildren(any(ProcessingBalance.class));
    }

    @Test
    public void getProcessBalance_FiscalYearNull() {
        fundingNode.target = new MonetaryValue(1);
        String currentFiscalYear = "2019";
        BigDecimal consumptionRate = new BigDecimal(10.0);
        Date exhaustionDate = new Date();
        fundingNode.fiscalYear = null;
        fundingNode.children = new ArrayList<>();
        FundingNodeChild child = new FundingNodeChild();
        child.target = new MonetaryValue(1);
        child.balances = new Balances();
        child.balances.total = new MonetaryValue(2);
        fundingNode.children.add(child);

        doReturn(consumptionRate).when(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class) );
        doReturn(exhaustionDate).when(factory).calculateExhaustionDate(new MonetaryValue(0.0), consumptionRate, null );
        doNothing().when(factory).getChildren(any(ProcessingBalance.class));

        factory.getProcessingBalance(fundingNode);

        verify(financeCommonUtil, times(0)).getCurrentFiscalYear();
        verify(factory, times(0)).getDaysSinceFyStart(any(int.class));
        verify(factory).calculateConsumptionRate(any(long.class),any(MonetaryValue.class), any(MonetaryValue.class));
        verify(factory).calculateExhaustionDate(new MonetaryValue(0.0), consumptionRate, null);
        verify(factory).getChildren(any(ProcessingBalance.class));
    }

    @Test
    public void getChildren() {
        fundingNode.children = new ArrayList<>();
        fundingNode.children.add(new FundingNodeChild());

        doReturn(processingBalance).when(factory).getProcessingBalance(any(FundingNodeChild.class));

        factory.getChildren(processingBalance);

        verify(factory).getProcessingBalance(any(FundingNodeChild.class));
    }

    @Test
    public void getChildren_EmptyList() {
        fundingNode.children = new ArrayList<>();

        factory.getChildren(processingBalance);

        verify(factory, times(0)).getProcessingBalance(any(FundingNode.class));
    }

    @Test
    public void getChildren_NullChildren() {
        fundingNode.children = null;

        factory.getChildren(processingBalance);

        verify(factory, times(0)).getProcessingBalance(any(FundingNode.class));
    }

    @Test
    public void calculateExhaustionDate() {
        Date endDate = new Date();
        MonetaryValue availableBalance = new MonetaryValue(100.0);
        BigDecimal consumptionRate = new BigDecimal(1.0);

        factory.calculateExhaustionDate(availableBalance, consumptionRate, endDate);
    }

    @Test
    public void calculateExhaustionDate_NullEndDate() {
        Date endDate = null;
        MonetaryValue availableBalance = new MonetaryValue(100.0);
        BigDecimal consumptionRate = new BigDecimal(1.0);

        factory.calculateExhaustionDate(availableBalance, consumptionRate, endDate);
    }

    @Test
    public void calculateExhaustionDate_ZeroConsumption() {
        Date endDate = new Date();
        MonetaryValue availableBalance = new MonetaryValue(100.0);
        BigDecimal consumptionRate = new BigDecimal(0.0);

        factory.calculateExhaustionDate(availableBalance, consumptionRate, endDate);
    }

    @Test
    public void calculateAvailableBalanceStockTest() {
        MonetaryValue target = new MonetaryValue(100d);
        Balances balances = getBalances();
        String name = "name";
        IAvailableBalanceCalculator calculator = Mockito.mock(IAvailableBalanceCalculator.class);
        Mockito.when(cdiUtil.getNamedClass(name, IAvailableBalanceCalculator.class)).thenReturn(calculator);
        MonetaryValue expected = new MonetaryValue(91d);
       doNothing().when(calculator).calculate(target, balances);

        factory.calculateAvailableBalance(name, target, balances);

        Mockito.verify(cdiUtil).getNamedClass(name, IAvailableBalanceCalculator.class);
        Mockito.verify(calculator).calculate(target, balances);

    }

    @Test
    public void calculateAvailableBalanceOtherTest() {
        MonetaryValue target = new MonetaryValue(100d);
        Balances balances = getBalances();
        IAvailableBalanceCalculator calculator = Mockito.mock(IAvailableBalanceCalculator.class);
        String name = "name";
        Mockito.when(cdiUtil.getNamedClass(name, IAvailableBalanceCalculator.class)).thenReturn(calculator);
        MonetaryValue expected = new MonetaryValue(96d);
        doNothing().when(calculator).calculate(target, balances);

        factory.calculateAvailableBalance(name, target, balances);

        Mockito.verify(cdiUtil).getNamedClass(name, IAvailableBalanceCalculator.class);
        Mockito.verify(calculator).calculate(target, balances);

    }

    @Test
    public void calculateConsumptionRate1() {

        long days = 50;
        MonetaryValue target = new MonetaryValue(300);
        MonetaryValue availableBalance = new MonetaryValue(200);

        BigDecimal result = factory.calculateConsumptionRate(days, target, availableBalance);

        BigDecimal expected = new BigDecimal("2");
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    public void calculateConsumptionRate2() {

        long days = 0;
        MonetaryValue target = new MonetaryValue(300);
        MonetaryValue availableBalance = new MonetaryValue(300);

        BigDecimal result = factory.calculateConsumptionRate(days, target, availableBalance);

        assertNotNull(result);
        assertEquals(new BigDecimal(0), result);
    }

    @Test
    public void getDaysSinceFyStartTest() {
        LocalDate today = LocalDate.now();

        long result = factory.getDaysSinceFyStart(today.getMonth().getValue());

        assertEquals(today.getDayOfMonth(), result);
    }

    @Test
    public void getDaysSinceFyStartTest_Greater() {
        LocalDate today = LocalDate.now();
        int fyMonth = 10;
        int  currMonth = today.getMonth().getValue();
        int year = today.getYear();
        if (currMonth < fyMonth) {
            year --;
        }
        LocalDate startFY = LocalDate.of(year, fyMonth, 1);

        Long expected = today.toEpochDay() - startFY.toEpochDay() + 1;

        Long result = factory.getDaysSinceFyStart(fyMonth);

        assertEquals(expected, result);
    }

    @Test
    public void getDaysSinceFyStartTest_Less() {
        LocalDate today = LocalDate.now();
        int month = today.getMonth().getValue();

        if (month > 1) {
            month = month - 1;
        } else {
            month = 12;
        }

        long result = factory.getDaysSinceFyStart(month);

        assertTrue(result < 63);
    }

    private Balances getBalances() {

        Balances balances = new Balances();
        balances.obligations = new MonetaryValue(5);
        balances.commitments = new MonetaryValue(4);
        balances.credits = new MonetaryValue(2);
        balances.rSales = new MonetaryValue(3);
        balances.surcharges = new MonetaryValue(6);

        return balances;
    }

    @Test
    public void hasAvailableUsageTest() {

        MonetaryValue target = new MonetaryValue(15);
        fundingNode.target = target;
        ProcessingBalance processingBalance = new ProcessingBalance();
        processingBalance.childTargets = new MonetaryValue(10);

        doReturn(processingBalance).when(factory).getChildUsageTargets(fundingNode);

        boolean hasAvailableUsage = factory.hasAvailableUsage(fundingNode);

        assertTrue(hasAvailableUsage);

    }

    @Test
    public void equalHasAvailableUsageTest() {

        MonetaryValue target = new MonetaryValue(10);
        fundingNode.target = target;
        ProcessingBalance processingBalance = new ProcessingBalance();
        processingBalance.childTargets = new MonetaryValue(10);

        doReturn(processingBalance).when(factory).getChildUsageTargets(fundingNode);

        boolean hasAvailableUsage = factory.hasAvailableUsage(fundingNode);

        assertTrue(hasAvailableUsage);

    }

    @Test
    public void notHasAvailableUsageTest() {

        MonetaryValue target = new MonetaryValue(10);
        fundingNode.target = target;
        ProcessingBalance processingBalance = new ProcessingBalance();
        processingBalance.childTargets = new MonetaryValue(15);

        doReturn(processingBalance).when(factory).getChildUsageTargets(fundingNode);

        boolean hasAvailableUsage = factory.hasAvailableUsage(fundingNode);

        assertFalse(hasAvailableUsage);

    }
}
