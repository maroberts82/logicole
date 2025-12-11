package logicole.servers.finance.business.balance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.finance.business.utils.FinanceCommonUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ProcessingBalanceFactory {
    @Inject
    private FinanceCommonUtil financeCommonUtil;

    @Inject
    private CdiUtil cdiUtil;
    public List<ProcessingBalance> getProcessingBalances(List<FundingNode> nodes) {
        List<ProcessingBalance> balances = new ArrayList<>();
        for (FundingNode node: nodes) {
            balances.add(getProcessingBalance(node));
        }
        return balances;
    }

    public ProcessingBalance getProcessingBalance(FundingNode node) {
        ProcessingBalance balance = new ProcessingBalance();
        balance.fundingNodeRef = node.getRef();
        balance.fundingNode = node;

        if (node.target != null) {
            long days = 365;
            Date endDate = null;
            if (node.fiscalYear != null) {
                LocalDate endFiscalYearLocal =  LocalDate.of(Integer.parseInt(node.fiscalYear), 10, 1);
                endDate = Date.from(endFiscalYearLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());
                if (node.fiscalYear.equals(financeCommonUtil.getCurrentFiscalYear())) {
                    days = getDaysSinceFyStart(10);
                }
            }

            balance.consumptionRate = calculateConsumptionRate(
                    days, node.target, node.balances.availableBalance);
            balance.exhaustionDate = calculateExhaustionDate(node.balances.availableBalance,
                    balance.consumptionRate, endDate);
            if (balance.exhaustionDate != null) {
                balance.isNearExhaustion = ChronoUnit.DAYS.between((new Date()).toInstant(),
                        balance.exhaustionDate.toInstant()) <= 6;
            }

            getChildUsageTargets(balance);

            getTotalUsage(balance, node.target);
        }

        getChildren(balance);
        return balance;
    }

    public void getTotalUsage(ProcessingBalance balance, MonetaryValue target) {
        balance.totalUsage = new MonetaryValue(balance.childTargets.getDoubleVal() +
                balance.childTargetsExcessUsage.getDoubleVal() +
                balance.childNoTargetUsage.getDoubleVal());
        balance.usableAvailableBalance = target.subtract(balance.totalUsage);
    }

    public ProcessingBalance getProcessingBalance(FundingNodeChild child) {
        ProcessingBalance balance = new ProcessingBalance();
        balance.fundingNodeRef = child.getRef();
        balance.fundingNodeChild = child;

        if (child.target != null) {
            long days = 365;
            Date endDate = null;
            if (child.fiscalYear != null) {
                LocalDate endFiscalYearLocal =  LocalDate.of(Integer.parseInt(child.fiscalYear), 10, 1);
                endDate = Date.from(endFiscalYearLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());
                if (child.fiscalYear.equals(financeCommonUtil.getCurrentFiscalYear())) {
                    days = getDaysSinceFyStart(10);
                }
            }

            balance.consumptionRate = calculateConsumptionRate(
                    days, child.target, child.balances.availableBalance);
            balance.exhaustionDate = calculateExhaustionDate(child.balances.availableBalance,
                    balance.consumptionRate, endDate);
            if (balance.exhaustionDate != null) {
                balance.isNearExhaustion = ChronoUnit.DAYS.between((new Date()).toInstant(),
                        balance.exhaustionDate.toInstant()) <= 6;
            }

            getChildUsageTargets(balance);

            balance.totalUsage = new MonetaryValue(balance.childTargets.getDoubleVal() +
                    balance.childTargetsExcessUsage.getDoubleVal() +
                    balance.childNoTargetUsage.getDoubleVal());
            balance.usableAvailableBalance = child.target.subtract(balance.totalUsage);
        }

        getChildren(balance);
        return balance;
    }

    ProcessingBalance getChildUsageTargets(FundingNode node) {
        ProcessingBalance balance = new ProcessingBalance();
        balance.fundingNodeRef = node.getRef();
        balance.fundingNode = node;
        getChildUsageTargets(balance);
        return balance;
    }

    public void getChildUsageTargets(ProcessingBalance balance) {

        if (balance.fundingNode != null) {
            FundingNode node = balance.fundingNode;
            for (FundingNodeChild child : node.children) {
                if (child.target != null && child.target.greaterThanZero()) {
                    balance.childTargets = balance.childTargets.add(child.target);
                    if ((child.balances.total.compareTo(child.target)) > 0) {
                        balance.childTargetsExcessUsage =
                                balance.childTargetsExcessUsage.add(child.balances.total.subtract(child.target));
                    }
                } else {
                    balance.childNoTargetUsage = balance.childNoTargetUsage.add(child.balances.total);
                }
            }
        }
    }

    void getChildren(ProcessingBalance balance) {
        if (balance.fundingNode != null && balance.fundingNode.children != null && !balance.fundingNode.children.isEmpty()) {
            balance.children = new ArrayList<>();
            for (FundingNodeChild child : balance.fundingNode.children) {
                balance.children.add(getProcessingBalance(child));
            }
        }
    }

    Date calculateExhaustionDate(MonetaryValue availableBalance, BigDecimal consumptionRate, Date endDate) {
        Date exhaustionDate = endDate;
        if (consumptionRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal days = availableBalance.divide(consumptionRate);
            if (days.doubleValue() > 365d) {
                days = new BigDecimal(365);
            }
            Double roundedDays = Math.ceil(days.doubleValue());
            Long longDays = roundedDays.longValue();
            LocalDate projectedExhaustion = LocalDate.now().plusDays(longDays);
            exhaustionDate = Date.from(projectedExhaustion.atStartOfDay(ZoneId.systemDefault()).toInstant());
            if (endDate != null && exhaustionDate.after(endDate)) {
                exhaustionDate = endDate;
            }
        }
        return exhaustionDate;
    }

    long getDaysSinceFyStart(int fyStartMonth) {
        LocalDate today = LocalDate.now();
        LocalDate fyStart;

        if (today.getMonth().getValue() >= fyStartMonth) {
            fyStart = LocalDate.of(today.getYear(), fyStartMonth, 1);
        } else {
            fyStart = LocalDate.of(today.getYear() - 1, fyStartMonth, 1);
        }

        return  ChronoUnit.DAYS.between(fyStart, today);
    }

    BigDecimal calculateConsumptionRate(long daysSinceFYStart, MonetaryValue target, MonetaryValue availableBalance) {
        Double consumptionRate = 0d;
        Double amountSpent = (target.subtract(availableBalance)).getDoubleVal();
        if (amountSpent > 0) {
            consumptionRate = amountSpent / daysSinceFYStart;
        }
        return new BigDecimal(consumptionRate);
    }

    public void calculateAvailableBalance(String calculationName, MonetaryValue target, Balances balances) {

        if (StringUtil.isEmptyOrNull(calculationName)) {
            calculationName = "defaultAvailableBalanceCalculator";
        }
        IAvailableBalanceCalculator calculator = cdiUtil.getNamedClass(calculationName, IAvailableBalanceCalculator.class);

        calculator.calculate(target, balances);
    }

    public boolean hasAvailableUsage(FundingNode node) {
        //MonetaryValue target = node.target;
        MonetaryValue target = node.target;
        ProcessingBalance processingBalance = getChildUsageTargets(node);

        boolean hasUsage = false;
        if (target.compareTo(processingBalance.childTargets) >= 0) {
            hasUsage = true;
        }
        return hasUsage;
    }

    public boolean hasAvailableUsage(FundingNodeChild child) {
        MonetaryValue target = child.target;
        ProcessingBalance processingBalance = getCategorydUsageTargets(child);

        boolean hasUsage = false;
        if (target.compareTo(processingBalance.childTargets) >= 0) {
            hasUsage = true;
        }
        return hasUsage;
    }

    ProcessingBalance getCategorydUsageTargets(FundingNodeChild child) {
        ProcessingBalance balance = new ProcessingBalance();
        balance.fundingNodeRef = child.getRef();
        balance.fundingNodeChild = child;
        getCategorydUsageTargets(balance);
        return balance;
    }

    void getCategorydUsageTargets(ProcessingBalance balance) {

        if (balance.fundingNodeChild != null) {
            FundingNodeChild child = balance.fundingNodeChild;
            for (FundingCategory category : child.categories) {
                if (category.target != null && category.target.compareTo(MonetaryValue.ZERO) > 0) {
                    balance.categoryTargets = balance.categoryTargets.add(category.target);
                    if ((category.balances.total.compareTo(category.target)) > 0) {
                        balance.categoryTargetsExcessUsage =
                                balance.categoryTargetsExcessUsage.add(category.balances.total.subtract(category.target));
                    }
                } else {
                    balance.categoryTargetsExcessUsage = balance.categoryTargetsExcessUsage.add(category.balances.total);
                }
            }
        }
    }

    public void calculateAvailableBalanceRecursive(FundingNode fundingNode) {
        if (fundingNode.fundingSourceRefs.isEmpty()) return;

        // For funded programs all funding sources will use the same available balance calculation
        if (ListUtil.isEmpty(fundingNode.fundingSourceRefs)) {
            throw new ApplicationException(String.format("Funding Node - %s does not have a related Funding Source", fundingNode.name));
        }
        String availableBalanceName = fundingNode.fundingSourceRefs.get(0).availableBalanceCalculation;
        calculateAvailableBalance(availableBalanceName, fundingNode.target, fundingNode.balances);

        for (FundingNodeChild child: fundingNode.children) {
            calculateAvailableBalance(availableBalanceName, child.target, child.balances);
            calculateAvailableBalance(availableBalanceName, child.categories);
        }
    }

    public void calculateAvailableBalance(String calcName, List<FundingCategory> categories) {

        for (FundingCategory category: categories) {
            calculateAvailableBalance(calcName, category.target, category.balances);
        }
    }
}
