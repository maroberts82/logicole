package logicole.servers.finance;

import logicole.common.restserver.JaxRsModuleApplication;
import logicole.servers.finance.business.ingest.FinanceIngestMicroservice;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("finance");

        moduleResources.add(FinanceAdminMicroservice.class);
        moduleResources.add(FinanceDataMigrationMicroservice.class);
        moduleResources.add(FinanceProcessingMicroservice.class);
        moduleResources.add(FinanceValidationMicroservice.class);
        moduleResources.add(FinanceRolloverMicroservice.class);
        moduleResources.add(PurchaseCardMicroservice.class);
        moduleResources.add(PurchaseCardRegisterMicroservice.class);
        moduleResources.add(PurchaseCardWorkflowMicroservice.class);
        moduleResources.add(FinanceIngestMicroservice.class);
        moduleResources.add(FinanceReferenceDataMicroservice.class);
    }

}
