package logicole.common.datamodels.workorder;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.RealPropertyFunding;

public class WorkOrderFinanceRequestFundInfo {
    public static final String FUND_TYPE_LABOR = "Labor Costs";
    public static final String FUND_TYPE_MATERIAL = "Material Costs";
    public static final String FUND_TYPE_PARTS = "Parts Costs";

    public RealPropertyFunding fund;
    public MonetaryValue transactionalAmount;
    public boolean isIncrease;
    public String action;
    public String fundType;

    public WorkOrderFinanceRequestFundInfo(RealPropertyFunding fund, MonetaryValue transactionalAmount, boolean isIncrease, String action, String fundType) {
        this.fund = fund;
        this.transactionalAmount = transactionalAmount;
        this.isIncrease = isIncrease;
        this.action = action;
        this.fundType = fundType;
    }
}
