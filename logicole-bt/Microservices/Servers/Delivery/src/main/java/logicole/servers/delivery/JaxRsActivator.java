package logicole.servers.delivery;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("delivery");
        moduleResources.add(DeliveryMicroservice.class);
        moduleResources.add(DueOutMicroservice.class);
    }

}
