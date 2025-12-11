package logicole.common.datamodels.realpropertyproject.project;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.MilestoneRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ProjectMilestoneDueInfo extends PersistedEntity {
    public String projectNumber;
    public String title;
    public String siteName;
    public MilestoneRef milestoneRef;
    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date projectedCompletionDate;
    public Integer percentComplete;
    @LcJsonFormatDate
    public Date actualCompletionDate;
    public String constructionFiscalYear;
    public Boolean isRecordActive;
}
