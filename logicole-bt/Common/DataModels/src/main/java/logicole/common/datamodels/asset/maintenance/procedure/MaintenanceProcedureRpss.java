package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceProcedureRpss {

    public String procedureIdentifier;
    public String serviceSpecificMaint;
    public String frequency;
    public String facilitySubsystem;
    public String facilitySystem;
    public String assemblyCategory;
    public String nomenclature;
    public Float estimatedLaborHours;
    public String safetyPrecautions;
    public String agencyName;
    public String accreditationParagraph;
    public String accreditationReference;
    public String ambulatoryParagraph;
    public String ambulatoryReference;
    public String procedureType;
    public String maintDriverAgency;
    public String maintDriverRefAndYear;
    public String maintDriverPara;
    public String specialtyShop;
    public String ipiCandidate;
    public String ipiNotes;

    // tasks can be provided either as a List (preferred) or a linefeed-delimited String
    public List<String> tasksList = new ArrayList<>();
    public String tasksString;

    // toolsAndMaterials can be provided either as a List (preferred) or a linefeed-delimited String
    public List<String> toolsAndMaterialsList = new ArrayList<>();
    public String toolsAndMaterialsString;

    // procedureOccupancyTypes can be provided either as a List (preferred) or a comma-delimited String
    public List<EProcedureOccupancyType> procedureOccupancyTypesList = new ArrayList<>();
    public String procedureOccupancyTypesString;

}
