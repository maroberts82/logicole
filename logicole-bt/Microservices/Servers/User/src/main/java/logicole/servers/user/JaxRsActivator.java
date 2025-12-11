package logicole.servers.user;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("user");

        moduleResources.add(UserMicroservice.class);
        moduleResources.add(RoleMicroservice.class);
        moduleResources.add(PermissionMicroservice.class);
        moduleResources.add(InvitationMicroservice.class);
        moduleResources.add(UserRequestMicroservice.class);
    }

}
