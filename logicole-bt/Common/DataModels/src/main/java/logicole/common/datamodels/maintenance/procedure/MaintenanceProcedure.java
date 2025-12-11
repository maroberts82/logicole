package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.organization.OrganizationRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

// Maintenance related classes and processes will eventually be migrated to the 'maintenance' code structure
public class MaintenanceProcedure extends logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure {

    public String procedureTitle;
    public Integer versionNumber;
    public boolean isDraft;
    public boolean isAgencyLevel;
    public OrganizationRef managedByNodeRef;
    public float inspectionHoursRequired;
    public float preventativeMaintenanceHoursRequired;
    public float calibrationHoursRequired;
    public float scheduledPartsReplacementHoursRequired;
    public String scope;
    public String precautions;
    public String specialTraining;
    public String author;
    public List<MaintenanceProcedureCatalogedPart> catalogedParts = new ArrayList<>();
    public List<MaintenanceProcedureGenericPart> genericParts = new ArrayList<>();
    public List<MaintenanceProcedureTestEquipmentSpecialTool> testEquipmentSpecialTools = new ArrayList<>();
    public List<MaintenanceProcedureMiscellaneousSupply> miscellaneousSupplies = new ArrayList<>();
    public List<Task> preventiveMaintenanceTasks = new ArrayList<>();
    public List<Task> inspectionTasks = new ArrayList<>();
    public List<CalibrationTask> calibrationTasks = new ArrayList<>();
    public List<Task> scheduledPartsReplacementTasks = new ArrayList<>();
    public List<Task> acceptanceInspectionTasks = new ArrayList<>();
    public List<CalibrationTask> acceptanceCalibrationTasks = new ArrayList<>();
    public List<MaintenancePlanRef> maintenancePlanRefs = new ArrayList<>();
    public MedicalEquipmentMaintenanceProcedureSummary derivedFromProcedureSummary;

    @JsonIgnore
    @BsonIgnore
    public MedicalEquipmentMaintenanceProcedureSummary getSummary() {
        MedicalEquipmentMaintenanceProcedureSummary summary = new MedicalEquipmentMaintenanceProcedureSummary();
        summary.id = getId();
        summary.procedureTitle = this.procedureTitle;
        summary.versionNumber = this.versionNumber;
        summary.procedureIdentifier = this.procedureIdentifier;
        summary.managedByNodeId = this.managedByNodeRef != null ? this.managedByNodeRef.id : null;
        return summary;
    }
}
