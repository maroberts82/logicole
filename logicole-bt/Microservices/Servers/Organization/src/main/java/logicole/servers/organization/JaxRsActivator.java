package logicole.servers.organization;

import logicole.common.restserver.JaxRsModuleApplication;
import logicole.servers.organization.business.OrganizationHierDataManager;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("organization");
        moduleResources.add(OrganizationMicroservice.class);
        moduleResources.add(ProviderMicroservice.class);
        moduleResources.add(OrganizationTreeStructureMicroservice.class);
        moduleResources.add(OrganizationHierDataMicroservice.class);
        moduleResources.add(BusinessServiceDefinitionMicroservice.class);
    }

}
