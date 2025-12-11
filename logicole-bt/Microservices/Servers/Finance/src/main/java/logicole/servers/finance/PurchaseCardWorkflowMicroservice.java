package logicole.servers.finance;

import logicole.common.crossservice.workflow.BaseWorkflowMicroservice;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PurchaseCardWorkflowMicroservice extends BaseWorkflowMicroservice<PurchaseCard> {

    public PurchaseCardWorkflowMicroservice() {
        super("Purchase Card Workflow");
    }

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseInfo("finance", "PurchaseCard", PurchaseCard.class);
    }

}
