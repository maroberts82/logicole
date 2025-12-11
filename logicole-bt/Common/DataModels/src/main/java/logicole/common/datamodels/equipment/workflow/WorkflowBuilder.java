package logicole.common.datamodels.equipment.workflow;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.process.Review;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.user.UserProfile;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowBuilder {

    public UserProfile user;
    public UserProfile reviewUser;
    public EquipmentRequest request;
    public WorkflowProcessing wfProcessing;
    public WorkflowDefinition wfDefinition;
    public List<Review> reviews = new ArrayList<>();

    public WorkflowBuilder() {}

    public WorkflowBuilder(EquipmentRequest request, WorkflowProcessing wfProcessing, WorkflowDefinition wfDefinition, UserProfile user,
                           UserProfile reviewUser, List<Review> reviews) {
        this.request = request;
        this.wfProcessing = wfProcessing;
        this.wfDefinition = wfDefinition;
        this.user = user;
        this.reviewUser = reviewUser;
        this.reviews = reviews;
    }
}
