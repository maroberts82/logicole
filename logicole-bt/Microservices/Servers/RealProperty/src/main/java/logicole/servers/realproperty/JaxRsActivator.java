package logicole.servers.realproperty;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("realproperty");
        moduleResources.add(AuthoritativeDataMicroservice.class);
        moduleResources.add(FacilityMicroservice.class);
        moduleResources.add(InstallationMicroservice.class);
        moduleResources.add(RealPropertyLookupMicroservice.class);
        moduleResources.add(DataloadMicroservice.class);
    }

}
