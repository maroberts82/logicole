package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.request.EBusinessEventType;

public class RPPlanFinanceRequestFundInfo {
    public RealPropertyProjectFund fund;
    public MonetaryValue transactionalAmount;
    public boolean isIncrease;
    public String action;
    public EBusinessEventType businessEventType;

    public RPPlanFinanceRequestFundInfo(RealPropertyProjectFund fund, MonetaryValue transactionalAmount, boolean isIncrease, String action) {
        this.fund = fund;
        if (transactionalAmount == null) {
            this.transactionalAmount = MonetaryValue.ZERO;
        } else {
            this.transactionalAmount = transactionalAmount;
        }
        this.isIncrease = isIncrease;
        this.action = action;
    }

    public RPPlanFinanceRequestFundInfo(RealPropertyProjectFund fund, MonetaryValue transactionalAmount, boolean isIncrease, String action, EBusinessEventType businessEventType) {
        this.fund = fund;
        this.transactionalAmount = transactionalAmount;
        this.isIncrease = isIncrease;
        this.action = action;
        this.businessEventType = businessEventType;
    }
}
