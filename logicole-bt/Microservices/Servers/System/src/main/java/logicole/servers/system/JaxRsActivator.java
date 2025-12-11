package logicole.servers.system;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("system");

        moduleResources.add(SystemMicroservice.class);
        moduleResources.add(SystemNotificationMicroservice.class);
        moduleResources.add(SystemFeatureFlagMicroservice.class);
        moduleResources.add(ApplicationNotificationMicroservice.class);
        moduleResources.add(ApplicationHistoryMicroservice.class);
        moduleResources.add(RecurringFunctionMicroservice.class);
        moduleResources.add(TagMicroservice.class);
        moduleResources.add(CustomizableTypeMicroservice.class);

    }

}
