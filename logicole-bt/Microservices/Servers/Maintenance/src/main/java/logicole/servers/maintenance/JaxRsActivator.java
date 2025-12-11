package logicole.servers.maintenance;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("maintenance");
        moduleResources.add(MaintenanceProcedureMicroservice.class);
        moduleResources.add(MaintenancePlanMicroservice.class);
        moduleResources.add(TechnicianMicroservice.class);
        moduleResources.add(MaintenanceTeamMicroservice.class);
        moduleResources.add(MaintenanceActivityMicroservice.class);
    }

}
