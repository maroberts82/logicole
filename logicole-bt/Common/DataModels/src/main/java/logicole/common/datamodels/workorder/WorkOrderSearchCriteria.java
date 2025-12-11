package logicole.common.datamodels.workorder;

import java.util.Date;
import java.util.List;

public class WorkOrderSearchCriteria {
    public Date fromDate;
    public Date toDate;
    public String orgId;
    public List<String> workflowDefinitionNames;
    public List<Integer> excludedWorkflowStepPositions;
    public List<String> includedLastActions;
}
