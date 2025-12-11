package logicole.common.datamodels.workorder;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class WorkOrderSummary {
    public String id;
    public String workOrderNumber;
    @LcJsonFormatDate
    public Date estimatedStartDate;
    public boolean isDeferred;
    public String deferredBy;
    public boolean isSectionInspection;
    public String requesterName;
    public String requesterContactNumber;
    public boolean isRolledUp;
    public String workflowCurrentStepName;
    public int workflowCurrentPosition;
    public CostSummary estimatedCostSummary;
    public boolean isSectionInspectionAllowed;

    public String getId() {
        return id;
    }
}
