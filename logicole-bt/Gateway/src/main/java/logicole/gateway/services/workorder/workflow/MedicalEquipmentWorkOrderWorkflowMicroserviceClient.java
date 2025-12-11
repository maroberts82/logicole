package logicole.gateway.services.workorder.workflow;

import logicole.apis.workorder.IMedicalEquipmentWorkOrderWorkflowMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class MedicalEquipmentWorkOrderWorkflowMicroserviceClient extends MicroserviceClient<IMedicalEquipmentWorkOrderWorkflowMicroserviceApi> {
    public MedicalEquipmentWorkOrderWorkflowMicroserviceClient() {
        super(IMedicalEquipmentWorkOrderWorkflowMicroserviceApi.class, "logicole-workorder");
    }

    @Produces
    public IMedicalEquipmentWorkOrderWorkflowMicroserviceApi getIMedicalEquipmentWorkOrderMicroserviceApi() {
        return createClient();
    }
}
