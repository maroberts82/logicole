package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.MonetaryValue;

import java.util.List;

public class RequirementEstimateCost {
    public String id;
    public MonetaryValue estimateWorkAmt;
    public List<RequirementEstimate> estimateList;
}
