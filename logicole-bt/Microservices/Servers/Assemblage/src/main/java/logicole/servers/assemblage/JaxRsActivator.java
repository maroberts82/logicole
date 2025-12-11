package logicole.servers.assemblage;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("assemblage");
        moduleResources.add(AssemblageMicroservice.class);
        moduleResources.add(AssemblageLookupMicroservice.class);
        moduleResources.add(AssemblageStagingMicroservice.class);
        moduleResources.add(AssemblageWorkflowMicroservice.class);
        moduleResources.add(AllowanceMicroservice.class);
        moduleResources.add(AllowanceImportMicroservice.class);
        moduleResources.add(AuthoritativeAssemblageSyncMicroservice.class);
        moduleResources.add(PostGresMicroservice.class);
    }
}
