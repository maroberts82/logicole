package logicole.gateway.services.finance.workflow;

import logicole.apis.finance.IPurchaseCardAcceptanceWorkflowMicroserviceApi;
import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.gateway.common.workflow.BaseWorkflowService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PurchaseCardAcceptanceWorkflowService extends BaseWorkflowService<PurchaseCard, IPurchaseCardAcceptanceWorkflowMicroserviceApi> {

    private static final String WORKFLOW_NAME = "PurchaseCardAcceptanceWorkflow";
    @Inject
    protected CurrentUserBT currentUserBT;

    public void create(PurchaseCard purchaseCard) {
        startAction(purchaseCard, WORKFLOW_NAME, purchaseCard.managedByOrganizationRef);
    }

    public PurchaseCard validate(PurchaseCard purchaseCard) {
        return takeAction(purchaseCard, EPurchaseCardWorkflowActionName.VALIDATE.displayText, currentUserBT.getCurrentUser());
    }

    public PurchaseCard cancel(PurchaseCard purchaseCard) {
        return takeAction(purchaseCard, EPurchaseCardWorkflowActionName.CANCEL.displayText, currentUserBT.getCurrentUser());
    }

    public PurchaseCard verify(PurchaseCard purchaseCard) {
        return takeAction(purchaseCard, EPurchaseCardWorkflowActionName.VERIFY.displayText, currentUserBT.getCurrentUser());
    }

    public PurchaseCard reject(PurchaseCard purchaseCard) {
        return takeAction(purchaseCard, EPurchaseCardWorkflowActionName.REJECT.displayText, currentUserBT.getCurrentUser());
    }

    public PurchaseCard fail(PurchaseCard purchaseCard) {
        return takeAction(purchaseCard, EPurchaseCardWorkflowActionName.FAIL.displayText, currentUserBT.getCurrentUser());
    }

    public PurchaseCard reset(PurchaseCard purchaseCard) {
        return takeAction(purchaseCard, EPurchaseCardWorkflowActionName.RESET.displayText, currentUserBT.getCurrentUser());
    }
}
