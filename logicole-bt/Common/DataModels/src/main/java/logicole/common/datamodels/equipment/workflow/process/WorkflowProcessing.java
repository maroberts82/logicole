package logicole.common.datamodels.equipment.workflow.process;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinitionRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;

import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowProcessing extends PersistedEntity implements IReferencedData {

    public String requestId;
    public Integer currentLevelId;
    public OrganizationRef currentNodeRef;
    public String currentStatus;
    public String currentOwnerRole;
    public Boolean isCompleted;
    public List<WorkflowLevelProcessing> levels = new ArrayList<>();
    public List<WorkflowComment> comments = new ArrayList<>();
    public List<WorkflowHistory> history = new ArrayList<>();
    @LcJsonFormatDate
    public Date submissionDate;
    public String updatedBy;
    @LcJsonFormatDate
    public Date updatedDate;
    public String notificationStatus;  // This is not persisted, only used to PT growl on response
    public String dmlssStatus;
    public String dmlssStatusMsg;
    public String dmlssReceivedDate;
    @LcJsonFormatDate
    public Date sentForProcurementDate;
    public WorkflowDefinitionRef workflowDefinitionRef = new WorkflowDefinitionRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public WorkflowProcessingRef getRef() {
        WorkflowLevelProcessing currentLevel = getCurrentLevel();

        WorkflowProcessingRef ref = new WorkflowProcessingRef();
        ref.id = getId();
        ref.sentForProcurementDate = this.sentForProcurementDate;
        ref.dmlssStatus = this.dmlssStatus;
        ref.dmlssStatusMsg = this.dmlssStatusMsg;
        ref.currentLevelStatus = currentLevel.status;
        ref.currentLevelName = currentLevel.levelName;
        ref.currentLevelLevelId = currentLevel.levelId;
        ref.currentLevelNodeTypeRef = currentLevel.nodeTypeRef;
        ref.currentNodeRef = this.currentNodeRef;
        ref.isCompleted = isCompleted;
        ref.workflowDefinitionRef = workflowDefinitionRef;
        return ref;
    }

    public WorkflowLevelProcessing getCurrentLevel() {
        return this.levels.get(this.currentLevelId);
    }
}
