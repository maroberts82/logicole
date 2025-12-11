package logicole.servers.dmlss;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("dmlss");
        moduleResources.add(DmlssMicroservice.class);
        moduleResources.add(LegacyDmlssHistoryMicroservice.class);
    }
}
