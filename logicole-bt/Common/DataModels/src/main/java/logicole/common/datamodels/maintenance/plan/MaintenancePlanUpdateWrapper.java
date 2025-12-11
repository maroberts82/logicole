package logicole.common.datamodels.maintenance.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenancePlanUpdateWrapper {
    public MaintenancePlan maintenancePlan;
    public boolean isLocalProcedureChanged;
    public MedicalEquipmentMaintenanceProcedureSummary oldLocalProcedure;
    public boolean isProcedureChanged;
    public MedicalEquipmentMaintenanceProcedureSummary oldProcedure;

    public MaintenancePlanUpdateWrapper() {

    }

    public MaintenancePlanUpdateWrapper(MaintenancePlan maintenancePlan) {
        this.maintenancePlan = maintenancePlan;
    }
}
