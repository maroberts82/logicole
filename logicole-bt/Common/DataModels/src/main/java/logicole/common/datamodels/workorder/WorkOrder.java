package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.ERiskFactor;
import logicole.common.datamodels.asset.schedule.ScheduleBusinessContact;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityTypeRef;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.datamodels.workflow.IWorkflowItem;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkOrder extends PersistedEntity implements IReferencedData, IWorkflowItem {
    public String workOrderNumber;
    public Integer dmlssWorkRequestSerial;
    public String dmlssWorkRequestNumber;
    public String dmlssWorkRequestState;
    @LcJsonFormatDate
    public Date dmlssWorkRequestMigratedDate;
    public UserProfileRef createdByRef;
    public String subject;
    public ClassificationTypeRef classificationTypeRef;
    public WorkOrderTypeRef workOrderTypeRef;
    public OrganizationRef managedByOrganizationRef;
    public String description;
    public String justification;
    @LcJsonFormatDate
    public Date createdDate;
    @LcJsonFormatDate
    public Date requestDate;
    public String requesterName;
    public String requesterContactNumber;
    public FacilityRef facilityRef;
    public List<AssetRef> assetRefs = new ArrayList<>();
    public AssetGroupRef assetGroupRef;
    public List<SpaceRef> spaceRefs = new ArrayList<>();
    public List<ZoneRef> zoneRefs = new ArrayList<>();
    public String otherLocation;
    public String fundingFiscalYear;
    public SiteRef siteRef;
    public MaintenanceProcedureRef maintenanceProcedureRef;
    public String scheduleType;
    public ScheduleRef scheduleRef;
    public int priorityNumber;
    public ScheduleBusinessContact scheduleBusinessContact;
    @LcJsonFormatDate
    public Date estimatedCompletionDate;
    @LcJsonFormatDate
    public Date estimatedStartDate;
    public CostSummary estimatedCostSummary = new CostSummary();
    public Float totalEstimatedLaborHours;
    public CostSummary actualCostSummary = new CostSummary();
    public Float totalActualLaborHours;
    public CostSummary reworkCostSummary = new CostSummary();
    public Float totalReworkLaborHours;
    public CostSummary qualityControlReworkCostSummary = new CostSummary();
    public Float totalQualityControlReworkLaborHours;
    public CostSummary qualityAssuranceReworkCostSummary = new CostSummary();
    public Float totalQualityAssuranceReworkLaborHours;
    public CostSummary finalAcceptanceReworkCostSummary = new CostSummary();
    public Float totalFinalAcceptanceReworkLaborHours;
    @LcJsonFormatDate
    public Date requestedCompletionDate;
    @LcJsonFormatDate
    public Date completionDate;
    public String completionBy;
    public EMaintenanceDomain workOrderDomain = EMaintenanceDomain.REAL_PROPERTY;
    public List<LegacyWorkRequestStatusHistory> legacyWorkRequestStatusHistory = new ArrayList<>();
    public List<LegacyQualityStatusHistory> legacyQualityControlStatusHistory = new ArrayList<>();
    public List<LegacyQualityStatusHistory> legacyQualityAssuranceStatusHistory = new ArrayList<>();
    public boolean isQualityControlSampled;
    public boolean isQualityControlRequired;
    public boolean isQualityAssuranceSampled;
    public boolean isQualityAssuranceRequired;
    public boolean isScheduled;
    public String closeOutReason;
    public String externalWorkOrderId;
    public PriorityGroupRef priorityGroupRef;
    public SeverityRef severityRef;
    public List<Attachment> attachments = new ArrayList<>();
    public boolean isDeferred;
    public String deferredBy;
    public boolean isSectionInspection;
    public WorkflowState workflowState;
    public WorkOrderSurvey workOrderSurvey = new WorkOrderSurvey();
    public boolean isSurveyCompleted;
    public List<Note> notes = new ArrayList<>();
    public MonetaryValue totalAssignmentsActualCosts;
    public List<Assignment> assignments = new ArrayList<>();
    public EnvironmentalImpactSummary environmentalImpactSummary = new EnvironmentalImpactSummary();
    public List<Standards> standards = new ArrayList<>();
    public List<Impact> impacts = new ArrayList<>();
    public List<Comment> comments = new ArrayList<>();
    public List<CustomFieldValue> customFieldValues = new ArrayList<>();
    public List<TagRef> tagRefList = new ArrayList<>();
    public List<NonCatalogPart> nonCatalogParts = new ArrayList<>();
    public boolean isRolledUp;
    public List<String> donatedResources = new ArrayList<>();
    public List<SectionRef> sectionRefs = new ArrayList<>();
    public List<AssociateWorkOrder> associateWorkOrders = new ArrayList<>();
    public RealPropertyProjectRef projectRef;
    public List<QualityEvent> qualityEvents = new ArrayList<>();
    public QualitySelection qualityControlSelection = null;
    public QualitySelection qualityAssuranceSelection = null;
    public ERelatedCause relatedCause;
    public RequirementRef requirementRef;
    public List<EquipmentInspection> equipmentInspectionList = new ArrayList<>();
    public boolean isMaximoWO;
    public boolean isSentToMaximo;
    public List<MaximoEventHistory> maximoEventHistories = new ArrayList<>();
    public CmmsExpenseCenterRef cmmsExpenseCenterRef;
    public List<ERiskFactor> assetRiskFactors = new ArrayList<>();
    public String clonedWorkOrderId;
    public EServiceRequestType requestType;
    public boolean isServiceRequest;
    public AssetRef assetRef;
    public MedicalEquipmentWrapper medicalEquipmentWrapper;
    public EWorkLocation workLocation;
    public String customerReferenceNumber;
    public String failureReason;
    public boolean isInoperable;
    @BsonIgnore
    public CalendarDays downTime;
    public List<DownTime> downTimes;
    public CalendarDays responseTime;
    public String conditionCode;
    public String maintenanceAssessment;
    public String serviceRequested;
    public String dmlssEngineeringFund;

    // Fields that are only used to pass data within the workflow processes, these should not be saved to the DB
    @BsonIgnore
    public Comment newComment;
    @BsonIgnore
    public FacilityTypeRef facilityTypeRef;
    @BsonIgnore
    public QualityEvent newQualityEvent;
    @BsonIgnore
    public PriorityGroupRef newPriorityGroupRef;

    // workOrderRef in the Requirement model is not a circular Ref and is not related to this WO
    @Override
    @JsonIgnore
    @BsonIgnore
    public WorkOrderRef getRef() {
        WorkOrderRef ref = new WorkOrderRef();
        ref.id = getId();
        ref.estimatedStartDate = this.estimatedStartDate;
        ref.isDeferred = this.isDeferred;
        ref.deferredBy = this.deferredBy;
        ref.isSectionInspection = this.isSectionInspection;
        ref.requesterName = this.requesterName;
        ref.requesterContactNumber = this.requesterContactNumber;
        ref.isRolledUp = this.isRolledUp;
        ref.workOrderNumber = this.workOrderNumber;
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

    @JsonIgnore
    @BsonIgnore
    public WorkOrderSummary getSummary() {
        WorkOrderSummary workOrderSummary = new WorkOrderSummary();
        workOrderSummary.id = getId();
        workOrderSummary.workOrderNumber = workOrderNumber;
        workOrderSummary.estimatedStartDate = estimatedStartDate;
        workOrderSummary.isDeferred = isDeferred;
        workOrderSummary.deferredBy = deferredBy;
        workOrderSummary.isSectionInspection = isSectionInspection;
        workOrderSummary.requesterName = requesterName;
        workOrderSummary.requesterContactNumber = requesterContactNumber;
        workOrderSummary.isRolledUp = isRolledUp;
        workOrderSummary.estimatedCostSummary = estimatedCostSummary;

        if (workflowState != null) {
            workOrderSummary.workflowCurrentPosition = workflowState.currentPosition;
            if (workflowState.currentStep != null) {
                workOrderSummary.workflowCurrentStepName = workflowState.currentStep.name;
            }
        }

        return workOrderSummary;
    }
}
