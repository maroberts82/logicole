package logicole.servers.sale;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("sale");
        moduleResources.add(SellerMicroservice.class);
        moduleResources.add(FulfillmentMicroservice.class);
    }

}
