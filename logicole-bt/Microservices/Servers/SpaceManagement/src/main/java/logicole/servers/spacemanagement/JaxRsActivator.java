package logicole.servers.spacemanagement;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("spacemanagement");

        moduleResources.add(SpaceManagementMicroservice.class);
        moduleResources.add(DrawingLookupMicroservice.class);
        moduleResources.add(DrawingMicroservice.class);
        moduleResources.add(SpaceLookupMicroservice.class);
        moduleResources.add(FloorPlanConversionMicroservice.class);
        moduleResources.add(COBieMicroservice.class);
        moduleResources.add(COBieBackgroundRequestMicroservice.class);
    }

}
