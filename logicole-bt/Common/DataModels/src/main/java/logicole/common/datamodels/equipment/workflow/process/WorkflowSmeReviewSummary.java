package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class WorkflowSmeReviewSummary {

    public String smeAreaName;
    public String userName;
    public String reviewStatus;

    @LcJsonFormatDate
    public Date date;
}
