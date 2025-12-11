package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalEquipmentMaintenanceProcedureSummary {
    public String id;
    public String procedureIdentifier;
    public String procedureTitle;
    public Integer versionNumber;
    public String managedByNodeId;
}
