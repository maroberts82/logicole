package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IInstallationMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class InstallationMicroserviceClient extends MicroserviceClient<IInstallationMicroserviceApi> {
    public InstallationMicroserviceClient() {
        super(IInstallationMicroserviceApi.class, "logicole-realproperty");
    }

    @Produces
    public IInstallationMicroserviceApi getIRealPropertyMicroserviceApi() {
        return createClient();
    }
}
