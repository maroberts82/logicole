package logicole.servers.realpropertyproject;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("realpropertyproject");
        moduleResources.add(RequirementMicroservice.class);
        moduleResources.add(RequirementLookupMicroservice.class);
        moduleResources.add(ProjectLookupMicroservice.class);
        moduleResources.add(ProjectMicroservice.class);
        moduleResources.add(RequirementWorkflowMicroservice.class);
        moduleResources.add(ProjectWorkflowMicroservice.class);
    }
}
