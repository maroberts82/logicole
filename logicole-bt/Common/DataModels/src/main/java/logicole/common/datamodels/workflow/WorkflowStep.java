package logicole.common.datamodels.workflow;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcDmlssFormatDateTime;

import java.util.Date;

public class WorkflowStep {
    public String name;
    @LcDmlssFormatDateTime
    public Date stepEntryDate;
    @LcDmlssFormatDateTime
    public Date actionDate;
    public String workflowActionName;
    public String previousActionName;
    public int previousStepPosition;
    public WorkflowStepDefinition workflowStepDefinition;
    public String message;
    public CurrentUserBtRef currentUserBtRef;
    public WorkflowStepDuration workflowStepDuration;

}
