package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.CapitalImproveReasonRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectCapitalImprovement {
    public CapitalImproveReasonRef capitalImproveReasonRef;
    @LcJsonFormatDate
    public Date placedInServiceDate;
    public Integer estimatedUsefulQuantity;
    public MonetaryValue recordedCost;
}
