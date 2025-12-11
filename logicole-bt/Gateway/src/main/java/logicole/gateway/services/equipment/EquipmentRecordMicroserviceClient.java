package logicole.gateway.services.equipment;


import logicole.apis.equipment.IEquipmentRecordMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EquipmentRecordMicroserviceClient extends MicroserviceClient<IEquipmentRecordMicroserviceApi> {
    public EquipmentRecordMicroserviceClient(){
        super(IEquipmentRecordMicroserviceApi.class, "logicole-equipment");
    }

    @Produces
    public IEquipmentRecordMicroserviceApi getIEquipmentRecordMicroserviceApi() {
        return createClient();
    }

}
