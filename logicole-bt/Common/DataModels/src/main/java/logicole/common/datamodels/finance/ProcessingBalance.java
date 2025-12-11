package logicole.common.datamodels.finance;

import logicole.common.datamodels.MonetaryValue;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class ProcessingBalance {
    public FundingNodeRef fundingNodeRef;
    public MonetaryValue childTargets = new MonetaryValue();
    public MonetaryValue childTargetsExcessUsage = new MonetaryValue();
    public MonetaryValue childNoTargetUsage = new MonetaryValue();
    public MonetaryValue totalUsage = new MonetaryValue();
    public MonetaryValue usableAvailableBalance = new MonetaryValue();
    public BigDecimal consumptionRate = new BigDecimal(0);
    public FundingNode fundingNode;
    public Date exhaustionDate;
    public List<ProcessingBalance> children;
    public FundingNodeChild fundingNodeChild;
    public boolean isNearExhaustion;
    public MonetaryValue categoryTargets = new MonetaryValue();
    public MonetaryValue categoryTargetsExcessUsage = new MonetaryValue();

}
