package logicole.common.datamodels.workorder;

import java.util.Date;

public class WorkOrderDashboardInfo {
    public long workLoadForNextMonth;
    public Date startOfWorkLoadMonth;
    public long workOrdersRequiringRework;
    public int activeOldWorkOrdersDays;
    public long activeOldWorkOrdersSize;
    public long workOrdersInFinalAcceptance;
    public long workOrdersInQualityControl;
    public long workOrdersInQualityAssurance;
    public long workOrdersAwaitingParts;
    public long workOrdersMarkedForFollowup;
    public int awaitingPartsDays;
    public long externalCmmsErrors;
    public long serviceRequestCancellationsSize;
    public long serviceRequestSubmittedSize;
}
