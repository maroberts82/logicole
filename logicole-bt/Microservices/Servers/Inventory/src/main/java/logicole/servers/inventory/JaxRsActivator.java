package logicole.servers.inventory;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("inventory");
        moduleResources.add(InventoryMicroservice.class);
        moduleResources.add(PlanningMicroservice.class);
        moduleResources.add(ReturnsMicroservice.class);
        moduleResources.add(AuditMicroservice.class);
        moduleResources.add(AccountabilityMicroservice.class);
        moduleResources.add(ExcessMicroservice.class);
        moduleResources.add(TransportationMicroservice.class);
        moduleResources.add(LocationMicroservice.class);

    }

}
