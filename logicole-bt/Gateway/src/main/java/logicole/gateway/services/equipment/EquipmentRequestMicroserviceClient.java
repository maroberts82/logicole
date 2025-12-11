package logicole.gateway.services.equipment;


import logicole.apis.equipment.IEquipmentRequestMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EquipmentRequestMicroserviceClient extends MicroserviceClient<IEquipmentRequestMicroserviceApi> {
    public EquipmentRequestMicroserviceClient() {
        super(IEquipmentRequestMicroserviceApi.class, "logicole-equipment");
    }

    @Produces
    public IEquipmentRequestMicroserviceApi getIEquipmentRequestMicroserviceApi() {
        return createClient();
    }
}
