package logicole.servers.workorder;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("workorder");
        moduleResources.add(CoreWorkOrderMicroservice.class);
        moduleResources.add(WorkOrderMicroservice.class);
        moduleResources.add(MedicalEquipmentWorkOrderMicroservice.class);
        moduleResources.add(WorkOrderWorkflowMicroservice.class);
    }

}
