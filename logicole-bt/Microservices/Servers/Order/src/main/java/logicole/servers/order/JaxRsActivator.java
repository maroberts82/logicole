package logicole.servers.order;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("order");
        moduleResources.add(OrderMicroservice.class);
        moduleResources.add(BuyerMicroservice.class);
        moduleResources.add(CartMicroservice.class);
        moduleResources.add(WishlistMicroservice.class);
    }

}
