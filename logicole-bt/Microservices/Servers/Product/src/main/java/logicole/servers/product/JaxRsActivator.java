package logicole.servers.product;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("product");
        moduleResources.add(ProductMicroservice.class);
        moduleResources.add(OfferMicroservice.class);
    }

}
