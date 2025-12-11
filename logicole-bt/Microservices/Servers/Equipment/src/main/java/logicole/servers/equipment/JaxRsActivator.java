package logicole.servers.equipment;

import logicole.common.restserver.JaxRsModuleApplication;


import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("equipment");
        moduleResources.add(EquipmentRecordMicroservice.class);
        moduleResources.add(EquipmentRequestMicroservice.class);
    }

}
