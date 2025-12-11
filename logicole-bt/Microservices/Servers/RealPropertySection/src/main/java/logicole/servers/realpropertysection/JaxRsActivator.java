package logicole.servers.realpropertysection;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("realpropertysection");
        moduleResources.add(SectionMicroservice.class);
        moduleResources.add(SectionLookupMicroservice.class);
        
    }

}
