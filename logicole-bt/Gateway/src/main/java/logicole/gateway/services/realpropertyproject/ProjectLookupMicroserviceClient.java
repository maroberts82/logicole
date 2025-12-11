package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IProjectLookupMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ProjectLookupMicroserviceClient extends MicroserviceClient<IProjectLookupMicroserviceApi> {

    public ProjectLookupMicroserviceClient() {
        super(IProjectLookupMicroserviceApi.class, "logicole-realproperty-project");
    }

    @Produces
    public IProjectLookupMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
