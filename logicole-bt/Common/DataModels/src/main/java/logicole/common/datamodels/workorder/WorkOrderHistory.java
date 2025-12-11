package logicole.common.datamodels.workorder;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class WorkOrderHistory {
    public String id;
    public String workOrderNumber;
    public String subject;
    public String currentStateName;
    public String closeOutReason;
    @LcJsonFormatDate
    public Date completionDate;
    public MonetaryValue totalActualCosts;

}
