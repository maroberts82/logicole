package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceRequest extends PersistedEntity {
    public String workOrderNumber;
    public String subject;
    public String description;
    public String justification;
    public String otherLocation;
    public ClassificationTypeRef classificationTypeRef;
    @LcJsonFormatDate
    public Date estimatedStartDate;
    @LcJsonFormatDate
    public Date requestDate;
    public String requesterName;
    public String requesterContactNumber;
    public PriorityGroupRef priorityGroupRef;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public WorkflowState workflowState;
    public String clonedWorkOrderId;
    public EServiceRequestType requestType;
    public List<AssetRef> assetRefs = new ArrayList<>();
    public List<SpaceRef> spaceRefs = new ArrayList<>();
    public List<Attachment> attachments = new ArrayList<>();
    public boolean isSurveyCompleted;
    @BsonIgnore
    public Comment newComment;
    public UserProfileRef createdByRef;
    @BsonIgnore
    public String reviewCompleteComment;
    @BsonIgnore
    public String requestCancelComment;
    @BsonIgnore
    public String facilityManagerCancelComment;
    @BsonIgnore
    public String finalAcceptanceAcceptComment;
}
