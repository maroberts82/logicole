package logicole.common.datamodels.workorder;

import java.util.ArrayList;
import java.util.List;

public class MedicalEquipmentWorkOrderSearchCriteria {
    public String orgId;
    public List<String> workflowDefinitionNames = new ArrayList<>();
    public List<String> workflowStepNames = new ArrayList<>();
}
