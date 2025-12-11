package logicole.gateway.services.assemblage.workflow;

import com.fasterxml.jackson.annotation.JsonValue;
import logicole.apis.assemblage.IAssemblageStagingWorkflowMicroserviceApi;
import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.gateway.common.workflow.BaseWorkflowService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class WorkflowService  extends BaseWorkflowService<AuthoritativeAssemblage, IAssemblageStagingWorkflowMicroserviceApi> {

    private static final String WORKFLOW_NAME = "AssemblageStagingWorkflow";
    @Inject
    protected CurrentUserBT currentUserBT;

    public void create(AuthoritativeAssemblage authoritativeAssemblage) {
        startAction(authoritativeAssemblage, WORKFLOW_NAME, authoritativeAssemblage.managedByNodeRef);
        takeAction(authoritativeAssemblage, EAssemblageStagingActions.DRAFT.displayText, currentUserBT.getCurrentUser());
    }

    public void edit(AuthoritativeAssemblage authoritativeAssemblage) {
        takeAction(authoritativeAssemblage, EAssemblageStagingActions.DRAFT.displayText, currentUserBT.getCurrentUser());
    }

    public AuthoritativeAssemblage sendForApproval(AuthoritativeAssemblage authoritativeAssemblage) {
        return takeAction(authoritativeAssemblage, EAssemblageStagingActions.SEND_FOR_APPROVAL.displayText, currentUserBT.getCurrentUser());
    }

    public AuthoritativeAssemblage recall(AuthoritativeAssemblage authoritativeAssemblage) {
        return takeAction(authoritativeAssemblage, EAssemblageStagingActions.RECALL.displayText, currentUserBT.getCurrentUser());
    }

    public AuthoritativeAssemblage approve(AuthoritativeAssemblage authoritativeAssemblage) {
        return takeAction(authoritativeAssemblage, EAssemblageStagingActions.APPROVED.displayText, currentUserBT.getCurrentUser());
    }

    public AuthoritativeAssemblage reject(AuthoritativeAssemblage authoritativeAssemblage) {
        return takeAction(authoritativeAssemblage, EAssemblageStagingActions.REJECTED.displayText, currentUserBT.getCurrentUser());
    }

    public AuthoritativeAssemblage published(AuthoritativeAssemblage authoritativeAssemblage) {
        return takeAction(authoritativeAssemblage, EAssemblageStagingActions.PUBLISHED.displayText, currentUserBT.getCurrentUser());
    }

    private enum EAssemblageStagingActions {
        DRAFT("Saved"),
        SEND_FOR_APPROVAL("Sent for Approval"),
        RECALL("Recall"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        PUBLISHED("Publish");


        public final String displayText;

        private static List<String> displayTextList = null;

        EAssemblageStagingActions(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return displayText;
        }
    }
}
