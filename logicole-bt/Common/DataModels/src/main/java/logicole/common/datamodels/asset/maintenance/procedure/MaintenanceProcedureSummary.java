package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceProcedureSummary extends PersistedEntity {
    public String summary;
    public String procedureIdentifier;
    public FrequencyRef frequencyRef;
    public String procedureType;
    public String regulatoryComplianceAction;
    public String regulatoryComplianceCode;
    public String regulatoryComplianceSubject;
    public SkillRef skillRef;
    public String specialtyShop;
    public NomenclatureRef nomenclatureRef;
    public FacilitySystemRef facilitySystemRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public AssemblyCategoryRef assemblyCategoryRef;
    public AuthoritativeSourceRef authoritativeSourceRef;
    public OrganizationRef owningOrganizationRef;
    public Boolean isActive;
    public String itemRecipient;
}
