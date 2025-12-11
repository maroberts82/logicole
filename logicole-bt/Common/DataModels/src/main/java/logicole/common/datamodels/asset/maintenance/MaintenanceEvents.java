package logicole.common.datamodels.asset.maintenance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceEvents {
    public String id;
    public EEventType eventType;
    public MaintenanceProcedureRef maintenanceProcedureRef;
    // public ScheduleRef scheduledRef;
    // public WorkOrderRef workOrderRef;
    // public AdHoc AdHoc;
    public Validation validation;
}
