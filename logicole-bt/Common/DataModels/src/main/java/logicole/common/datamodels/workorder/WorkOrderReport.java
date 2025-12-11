package logicole.common.datamodels.workorder;

import java.util.List;

public class WorkOrderReport {
    public List<String> workOrderIds;
    public boolean isWithActions;
    public boolean isWithEquipment;
    public boolean isWithSpecifications;
    public boolean isWithPassFail;
    public boolean isWithEngineering;
}
