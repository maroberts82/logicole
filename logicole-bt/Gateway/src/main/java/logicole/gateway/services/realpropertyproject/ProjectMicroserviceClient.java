package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IProjectMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ProjectMicroserviceClient extends MicroserviceClient<IProjectMicroserviceApi> {
    public ProjectMicroserviceClient(){
        super(IProjectMicroserviceApi.class, "logicole-realproperty-project");
    }

    @Produces
    public IProjectMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
