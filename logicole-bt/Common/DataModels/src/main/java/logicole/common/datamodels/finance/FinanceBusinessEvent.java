package logicole.common.datamodels.finance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.response.Balances;

public class FinanceBusinessEvent {
    public FinanceItem financeItem;
    public String description;
    public MonetaryValue amount;
    public Integer quantity;
    public MonetaryValue total;
    public String workRequirementNumber;
    public String projectNumber;
    public String contractNumber;
    public String projectContractType;
    public String fmOrgCode;
    public String fmOrgName;
    public MonetaryValue beforeTarget;
    public MonetaryValue afterTarget;
    public FundingNodeRef projectCenterRef;
    public FundingNodeRef expenseCenterRef;
    public Balances balanceUpdates;
    public FinanceDecision decision;
    public String fundCode;
}
