package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectAssignmentReason;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectAssign {
    public EProjectAssignmentReason assignmentReason;
    @LcJsonFormatDate
    public Date assignmentDate;
    @LcJsonFormatDate
    public Date completionDate;
    public ProjectBusinessContact businessContact;
}
