package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceProcedure extends PersistedEntity implements IReferencedData {
    public EMaintenanceDomain maintenanceProcedureDomain;
    public String procedureIdentifier;
    public String serviceSpecificMaint;
    public Integer dmlssProcSerial;
    public FrequencyRef frequencyRef;
    public FacilitySystemRef facilitySystemRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public AssemblyCategoryRef assemblyCategoryRef;
    public NomenclatureRef nomenclatureRef;
    public AuthoritativeSourceRef authoritativeSourceRef;
    public Float estimatedLaborHours;
    public List<String> tasks = new ArrayList<>();
    public String safetyPrecautions;
    public String agencyName;
    public String accreditationParagraph;
    public String accreditationReference;
    public String maintDriverAgency;
    public String maintDriver;
    public String maintDriverPara;
    public String ambulatoryParagraph;
    public String ambulatoryReference;
    public List<EProcedureOccupancyType> eProcedureOccupancyTypes = new ArrayList<>();
    public String procedureType;
    public RegulatoryComplianceActionRef regulatoryComplianceActionRef = new RegulatoryComplianceActionRef();
    public RegulatoryComplianceCodeRef regulatoryComplianceCodeRef = new RegulatoryComplianceCodeRef();
    public String regulatoryComplianceSubject;
    public String regulatoryParagraphNumber;
    public String regulatoryParagraphText;
    public SkillRef skillRef;
    public Boolean ipiCandidate;
    public String ipiNotes;
    public MonetaryValue estimatedMaterialCost;
    public boolean isActive;
    public String itemRecipient;
    public OrganizationRef owningOrganizationRef;  // TODO rename/migrate to managedByNodeRef when merging with HTM(?)
    public String clonedProcedureId;
    public List<Note> notes = new ArrayList<>();
    public List<Attachment> attachments = new ArrayList<>();
    public List<ToolsAndMaterial> toolsAndMaterials = new ArrayList<>();
    public List<Resource> resources = new ArrayList<>();
    public Review review = new Review();

    @Override
    @BsonIgnore
    @JsonIgnore
    public MaintenanceProcedureRef getRef() {
        MaintenanceProcedureRef ref = new MaintenanceProcedureRef();
        ref.id = getId();
        ref.procedureIdentifier = this.procedureIdentifier;
        ref.procedureType = this.procedureType;
        ref.estimatedLaborHours = this.estimatedLaborHours;
        ref.estimatedMaterialCost = this.estimatedMaterialCost;
        ref.frequencyRef = this.frequencyRef;
        ref.skillRef = this.skillRef;
        return ref;
    }

}