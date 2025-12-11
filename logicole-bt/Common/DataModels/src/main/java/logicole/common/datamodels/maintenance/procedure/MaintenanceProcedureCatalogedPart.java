package logicole.common.datamodels.maintenance.procedure;


import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;

public class MaintenanceProcedureCatalogedPart {
    public String catalogedPartId;
    public CatalogedPart catalogedPart;
    public int quantity;
    public EMaintenanceIntervalType maintenanceIntervalType;
}
