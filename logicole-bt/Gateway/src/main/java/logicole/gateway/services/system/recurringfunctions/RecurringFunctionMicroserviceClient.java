package logicole.gateway.services.system.recurringfunctions;

import logicole.apis.system.IRecurringFunctionMicroserviceApi;
import logicole.apis.system.ISystemConfigurationMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class RecurringFunctionMicroserviceClient extends MicroserviceClient<IRecurringFunctionMicroserviceApi> {
    public RecurringFunctionMicroserviceClient(){
        super(IRecurringFunctionMicroserviceApi.class, "logicole-system");
    }

    @Produces
    public IRecurringFunctionMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
