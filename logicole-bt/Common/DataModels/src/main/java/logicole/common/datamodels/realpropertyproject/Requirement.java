package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.*;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityTypeRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowProcess;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workflow.IWorkflowItem;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Requirement extends PersistedEntity implements IReferencedData, IWorkflowItem, IJournal {

    // header...
    public String requirementNumber;
    public String dmlssRequirementNumber;
    public String title;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public String interimFacilityNumber;
    public FacilityTypeRef facilityTypeRef;

    // location...
    public List<SpaceRef> spaceRefList = new ArrayList<>();
    public String otherLocation;

    // zones...
    public List<ZoneRef> zoneRefList = new ArrayList<>();

    // request info...
    public String requesterPhoneNumber;
    public String requesterEmail;
    public String requesterDesignation;
    @LcJsonFormatDate
    public Date    requestDate;
    public String requesterName;

    public String description;
    public String justification;

    // classification.
    public RequirementTypeRef typeRef;
    public RequirementCodeRef codeRef;
    public ERequirementClass requirementClass;
    public ERequirementPriority priority;
    public ERequirementProbability probability;
    public ERequirementCriticality criticality;
    public ERequirementHazardSeverity hazardSeverity;
    public RequirementCategoryRef categoryRef;
    public RequirementWorkMethodRef workMethodRef;
    public FacilitySystemRef primarySystemRef;
    public FacilitySubsystemRef primarySubsystemRef;

    // fy priority
    public List<RequirementPriority> priorityList = new ArrayList<>();

    // estimates..
    public String estimateSource;
    public ERequirementEstimateSourceType estimateSourceType;
    @LcJsonFormatDate
    public Date estimateDate;
    public String estimatorFirstName;       // TODO: REMOVE THIS ONE...
    public String estimatorLastName;        // TODO: REMOVE THIS ONE...
    public String estimatorPhone;
    public String estimatorEmail;
    public MonetaryValue estimateDesignAmt;
    public MonetaryValue estimateWorkAmt;
    public MonetaryValue temporaryFacilityCostAmt;
    public MonetaryValue equipmentCostAmt;
    //proposed Funding Sources
    public RequirementFundingSourceRef fundingSourceRef;
    //Execution Method
    public RequirementExecutionMethodRef executionMethodRef;
    public String estimatorName;

    // validation..
    public Date validationDate;
    public String validationSource;

    // estimate worksheet..
    public List<RequirementEstimate> estimateList = new ArrayList<>();
    public Boolean isIncludeOverheadInd;          // Include P/D in overhead costs.
    public Double estimateAdjustmentFactor;

    // estimate overhead.
    public List<RequirementOverhead> overheadList = new ArrayList<>();

    // asset
    public List<AssetRef> assetRefList = new ArrayList<>();

    // sections
    public List<SectionRef> sectionRefList = new ArrayList<>();

    // tags
    public List<TagRef> tagRefList = new ArrayList<>();

    public List<CustomFieldValue> customFieldValues = new ArrayList<>();

    // audit..
    @LcJsonFormatDate
    public Date lastAuditDate;
    public String lastAuditBy;

    // miscellaneous..
    public Boolean isRecordActive;
    public WorkOrderRef workOrderRef;

    // programType...
    public ERequirementProgramType programType;
    public Boolean isFciIndicator;
    public String engineeringNumber;
    public String designFiscalYear;
    public String programFiscalYear;
    public ERequirementSource requirementSource;
    public String localProjectNumber;
    public ERequirementProgramDesignStatus designStatus;
    public String designStatusExplanation;

    // area...
    public Double requirementArea;
    public String requirementAreaUom;
    public Double substandardArea;
    public String substandardAreaUom;
    public Double adequateArea;
    public String adequateAreaUom;

    //Analysis..
    public String impactNotProvided;
    public String currentSituation;
    public String requirementExplanation;
    public String hazmatInfo;
    public String projectExplanation;
    public String economicAnalysis;
    public String phasingSummary;
    public String otherProposedProjects;

    // package...
    public Boolean isPackageInd = false;
    public String packageRefId;
    public List<PackageChild> packageChildList;

    // attachment.
    public List<Attachment> attachments = new ArrayList<>();

    //Comments
    public List<RequirementComment> comments = new ArrayList<>();

    // dmlss
    public String siteDodaac;
    public Integer dmlssRequirementSerial;

    public RealPropertyProjectRef projectRef;

    public RequirementWorkflowProcess requirementWorkflowProcess;
    public WorkflowState workflowState;

    public List<Journal> journals = new ArrayList<>();

    public OrganizationRef managedByNodeRef;

    public List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories = new ArrayList<>();
    public List<RealPropertyProjectFund> requestFundList = new ArrayList<>();
    public List<RealPropertyProjectFund> programmedFundList = new ArrayList<>();
    public boolean showFunding;

    @Override
    @BsonIgnore
    @JsonIgnore
    public RequirementRef getRef() {
        RequirementRef ref = new RequirementRef();
        ref.id = getId();
        ref.requirementNumber = requirementNumber;
        ref.title = title;
        ref.siteDodaac = siteDodaac;
        ref.packageRefId = packageRefId;
        return ref;
    }

    @Override
    public WorkflowState getWorkflowState() {
        return workflowState;
    }

    @Override
    public void setWorkflowState(WorkflowState workflowState) {
        this.workflowState = workflowState;
    }

    @Override
    public List<Journal> getJournals() {
        return this.journals;
    }
}
