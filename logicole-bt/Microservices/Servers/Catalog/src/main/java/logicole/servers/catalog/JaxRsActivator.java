package logicole.servers.catalog;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("catalog");
        moduleResources.add(EnterpriseSourcingMicroservice.class);
        moduleResources.add(CatalogMicroservice.class);
        moduleResources.add(CatalogLookupMicroservice.class);
        moduleResources.add(CatalogChangeHistoryMicroservice.class);
        moduleResources.add(CatalogNotesMicroservice.class);
    }

}
