package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementOverheadType;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementOverhead {

    public ERequirementOverheadType overheadType;      //Overhead Costs Type
    public String overheadDescription;      //Overhead Costs Description
    public Double overheadPercentage;       //Overhead Cost Percentage
    public MonetaryValue overheadCost;      //Overhead cost Absolute value

}
