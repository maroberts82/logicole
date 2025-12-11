package logicole.common.datamodels.workorder;

import java.util.List;

public class UnscheduledWorkRequestForm extends WorkOrderForm {
    public List<ReportEquipment> equipment;
    public List<ReportEquipment> firstPageEquipment;
    public List<ReportRoom> rooms;
    public String unscheduledWorkOrders;

}
