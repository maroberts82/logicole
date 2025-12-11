package logicole.common.datamodels.finance.response;

import logicole.common.datamodels.MonetaryValue;

public class Balances {

    public Balances() {}
    public Balances(Balances src) {
        this.commitments = src.commitments;
        this.obligations = src.obligations;
        this.credits = src.credits;
        this.expenses = src.expenses;
        this.nonContractCommitments = src.nonContractCommitments;
        this.nSales = src.nSales;
        this.rSales = src.rSales;
        this.surcharges = src.surcharges;
        this.total = src.total;
        this.availableBalance = src.availableBalance;

    }
    public MonetaryValue commitments = new MonetaryValue();
    public MonetaryValue obligations = new MonetaryValue();
    public MonetaryValue credits = new MonetaryValue();
    public MonetaryValue expenses = new MonetaryValue();
    public MonetaryValue nonContractCommitments = new MonetaryValue();
    public MonetaryValue nSales = new MonetaryValue();
    public MonetaryValue rSales = new MonetaryValue();
    public MonetaryValue surcharges = new MonetaryValue();
    public MonetaryValue total = new MonetaryValue();
    public MonetaryValue availableBalance = new MonetaryValue();

    public boolean hasBalances() {
        return commitments.compareTo(MonetaryValue.ZERO) != 0
                || obligations.compareTo(MonetaryValue.ZERO) != 0
                || credits.compareTo(MonetaryValue.ZERO) != 0
                || expenses.compareTo(MonetaryValue.ZERO) != 0
                || nonContractCommitments.compareTo(MonetaryValue.ZERO) != 0
                || nSales.compareTo(MonetaryValue.ZERO) != 0
                || rSales.compareTo(MonetaryValue.ZERO) != 0
                || surcharges.compareTo(MonetaryValue.ZERO) != 0;
    }
}
