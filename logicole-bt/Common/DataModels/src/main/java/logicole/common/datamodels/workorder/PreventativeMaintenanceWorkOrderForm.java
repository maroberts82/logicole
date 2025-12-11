package logicole.common.datamodels.workorder;

import java.util.ArrayList;
import java.util.List;

public class PreventativeMaintenanceWorkOrderForm extends WorkOrderForm {
    public String nomenclatures;
    public String unscheduledWorkOrders;
    public ReportSchedule schedule;
    public List<ReportEquipment> equipment = new ArrayList<>();
    public WorkOrderReport workOrderReport;
    public String safetyPrecautions;
    public int totalEquipment;
}
