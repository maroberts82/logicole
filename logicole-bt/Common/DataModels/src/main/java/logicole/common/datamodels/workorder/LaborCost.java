package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LaborCost {
    public Float hours;
    public MonetaryValue cost;
    public LaborRateFactorRef laborRateFactorRef;
}
