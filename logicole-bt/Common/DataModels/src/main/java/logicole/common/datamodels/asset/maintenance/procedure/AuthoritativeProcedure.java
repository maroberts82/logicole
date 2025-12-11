package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.lookupdata.facility.OccupancyTypeRef;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeProcedure extends PersistedEntity  {
    public String procedureIdentifier;
    public String serviceSpecificMaint;
    public String frequency;
    public String facilitySystem;
    public String facilitySubsystem;
    public String assemblyCategory;
    public String nomenclature;
    public String estimatedLaborHours;
    public String tasks;
    public String safetyPrecautions;
    public String toolsAndMateriel;
    public String agencyName;
    public String accreditationParagraph;
    public String accreditationReference;
    public String procedureType;
    public String maintDriverAgency;
    public String maintDriver;
    public String maintDriverPara;
    public String ambulatoryParagraph;
    public String ambulatoryReference;
    public String occupancyType;
    public OccupancyTypeRef occupancyTypeRef;
    public String specialtyShop;
    public String ipiCandidate;
    public String ipiNotes;
    public AuthoritativeSourceRef authoritativeSourceRef;
    public FrequencyRef frequencyRef;
}
