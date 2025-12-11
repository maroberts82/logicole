package logicole.common.datamodels.workorder;

import java.util.List;

public class CostumerComplaintRecordForm extends WorkOrderForm {
    public String roomNumbers;
    public String estimatedStartDate;
    public List<ReportCleaningRequirement> cleaningRequirements;
}
