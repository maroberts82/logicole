package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.MilestoneRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectMilestone {
    public MilestoneRef milestoneRef;
    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date projectedCompletionDate;
    public Integer percentComplete;
    @LcJsonFormatDate
    public Date actualCompletionDate;
}
