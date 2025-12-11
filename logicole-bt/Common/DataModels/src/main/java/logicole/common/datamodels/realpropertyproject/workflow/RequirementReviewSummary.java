package logicole.common.datamodels.realpropertyproject.workflow;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class RequirementReviewSummary {
	public String level;
	public String organizationName;
    public String reviewDisplayName;
    public String userName;
    public String reviewStatus;
    public String comment;

    @LcJsonFormatDate
    public Date date;
}
