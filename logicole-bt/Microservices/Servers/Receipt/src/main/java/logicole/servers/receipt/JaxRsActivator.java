package logicole.servers.receipt;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("receipt");
        moduleResources.add(ReceiptMicroservice.class);
        moduleResources.add(ReceiptDetailMicroservice.class);
        moduleResources.add(DueInMicroservice.class);
    }

}
