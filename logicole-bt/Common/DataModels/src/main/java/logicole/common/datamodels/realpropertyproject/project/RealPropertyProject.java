package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.IJournal;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workflow.IWorkflowItem;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class RealPropertyProject extends PersistedEntity implements IReferencedData, IJournal, IWorkflowItem {

    public static final String LEGACY_CANCELLED_COMMENT = "DMLSS Legacy Milestone : CANCELLED";
    public static final String LEGACY_COMPLETED_COMMENT = "DMLSS Legacy Milestone : COMPLETED";

    
    // header...
    public String projectNumber;
    public String dmlssProjectNumber;
    public String title;
    public List<FacilityRef> facilityRefList = new ArrayList<>();
    public SiteRef siteRef;
    
    // request info...
    public ProjectRequest projectRequest;

    // space/location...
    public List<SpaceRef> spaceRefList = new ArrayList<>();

    // zone/location...
    public List<ZoneRef> zoneRefList = new ArrayList<>();

    // tags
    public List<TagRef> tagRefList = new ArrayList<>();

    public List<CustomFieldValue> customFieldValues = new ArrayList<>();

    // assets...
    public List<AssetRef> assetRefList = new ArrayList<>();

    // work orders...
    public List<WorkOrderRef> workOrderRefList = new ArrayList<>();

    // project dates...
    @LcJsonFormatDate
    public Date estimatedStartDate;
    @LcJsonFormatDate
    public Date estimatedEndDate;
    @LcJsonFormatDate
    public Date projectCompleteDate;
    @LcJsonFormatDate
    public Date projectCancelDate;

    // description...
    public String description;

    // justification...
    public String justification;

    // classification.
    public ProjectClassification projectClassification;

    // Capital Improvement...
    public ProjectCapitalImprovement capitalImprovement;

    // Priority
    public List<ProjectPriority> priorityList = new ArrayList<>();

    // estimate..
    public List<ProjectEstimate> projectEstimateList = new ArrayList<>();

    // Donated resources...
    public ProjectDonate projectDonate;

    // assignment...
    public List<ProjectAssign> assignList = new ArrayList<>();

    // coordination...
    public List<ProjectImpact> impactList = new ArrayList<>();

    // milestones...
    public List<ProjectMilestone> milestoneList = new ArrayList<>();

    // Project Contracts..
    public List<ProjectContract> projectContractList = new ArrayList<>();

    // Project POCs..
    public List<ProjectBusinessContact> businessContactList = new ArrayList<>();

    // Associated Requirements..
    public List<RequirementRef> requirementRefList = new ArrayList<>();

    // audit..
    public ProjectAudit projectAudit;

    // miscellaneous...
    public Boolean isRecordActive;

    // attachment.
    public List<Attachment> attachments = new ArrayList<>();

    // dmlss
    public String siteDodaac;
    public Integer dmlssProjectSerial;

    // associated projects
    public List<RealPropertyProjectRef> associatedProjectRefList = new ArrayList<>();

    // environmental impacts summary
    public EnvironmentalImpactSummary environmentalImpactSummary = new EnvironmentalImpactSummary();

    // checklist
    public List<ProjectChecklist> checklists = new ArrayList<>();

    public List<Journal> journals = new ArrayList<>();

    public WorkflowState workflowState;

    public List<ProjectChangeOrder> changeOrdersList = new ArrayList<>();

    //Comments
    public List<ProjectComment> comments = new ArrayList<>();


    public OrganizationRef managedByNodeRef;

    public List<RealPropertyProjectFund> requestFundList = new ArrayList<>();
    public List<RealPropertyProjectFund> programmedFundList = new ArrayList<>();
    
    @Override
    @BsonIgnore
    @JsonIgnore
    public RealPropertyProjectRef getRef() {
        RealPropertyProjectRef ref = new RealPropertyProjectRef();
        ref.id = getId();
        ref.projectNumber = projectNumber;
        ref.title = title;
        ref.siteDodaac = siteDodaac;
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
