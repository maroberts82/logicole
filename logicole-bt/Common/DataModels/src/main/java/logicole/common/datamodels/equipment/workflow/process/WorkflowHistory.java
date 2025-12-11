package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class WorkflowHistory {

    public String id;
    public String level;
    public String user;
    public String action;
    public String section;

    @LcJsonFormatDate
    public Date when;
}
