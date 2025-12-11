package logicole.gateway.services.help;

import logicole.apis.help.IHelpMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class HelpMicroserviceClient extends MicroserviceClient<IHelpMicroserviceApi> {

    public HelpMicroserviceClient() {
        super(IHelpMicroserviceApi.class, "logicole-help");
    }

    @Produces
    public IHelpMicroserviceApi getIHelpMicroserviceApi() {
        return createClient();
    }
}
