package logicole.servers.system;

import logicole.apis.system.ICustomizableTypeMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.general.customizabletype.CustomizableType;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.CustomizableTypeManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CustomizableTypeMicroservice extends Microservice implements ICustomizableTypeMicroserviceApi {

    public CustomizableTypeMicroservice() {
        super("System Customizable Type");
    }

    @Inject
    private CustomizableTypeManager customizableTypeManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = customizableTypeManager;
    }

    @Override
    public List<CustomizableType> getCustomizableTypes() {
        return customizableTypeManager.getCustomizableTypes();
    }
}
