package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class WorkflowComment {
    public Long id;
    public String firstName;
    public String lastName;
    public String comment;
    public String levelName;
    public String userId;
    @LcJsonFormatDate
    public Date created;
}