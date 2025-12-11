package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.system.frequency.FrequencyRef;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceProcedureRef extends ReferenceObject {
    public String procedureIdentifier;
    public String procedureType;
    public Float estimatedLaborHours;
    public MonetaryValue estimatedMaterialCost;
    public FrequencyRef frequencyRef;
    public SkillRef skillRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public FacilitySystemRef facilitySystemRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MaintenanceProcedureRef that = (MaintenanceProcedureRef) o;
        return Objects.equals(procedureIdentifier, that.procedureIdentifier) && Objects.equals(procedureType, that.procedureType) && Objects.equals(estimatedLaborHours, that.estimatedLaborHours) && Objects.equals(estimatedMaterialCost, that.estimatedMaterialCost) && Objects.equals(frequencyRef, that.frequencyRef) && Objects.equals(skillRef, that.skillRef) && Objects.equals(facilitySubsystemRef, that.facilitySubsystemRef) && Objects.equals(facilitySystemRef, that.facilitySystemRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), procedureIdentifier, procedureType, estimatedLaborHours, estimatedMaterialCost, frequencyRef, skillRef, facilitySubsystemRef, facilitySystemRef);
    }
}
