package logicole.common.datamodels.maintenance.procedure;

import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;

public class MaintenanceProcedureGenericPart {
    public String genericPartId;
    public GenericPartRef genericPartRef;
    public int quantity;
    public EMaintenanceIntervalType maintenanceIntervalType;
}
