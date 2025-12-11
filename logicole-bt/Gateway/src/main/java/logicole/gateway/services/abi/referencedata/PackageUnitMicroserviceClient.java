package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IPackageUnitMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class PackageUnitMicroserviceClient extends MicroserviceClient<IPackageUnitMicroserviceApi> {
    public PackageUnitMicroserviceClient() {
        super(IPackageUnitMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IPackageUnitMicroserviceApi getPackageUnitService() {
        return createClient();
    }
}

