package logicole.gateway.services.equipment.providers;

import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.general.exception.FatalProcessingException;
import logicole.gateway.services.equipment.EquipmentRequestService;
import logicole.gateway.services.organization.IOrgProvider;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("equipmentWorkflowDefinitionProvider")
public class EquipmentWorkflowDefinitionProvider implements IOrgProvider {

    @Inject
    private EquipmentRequestService equipmentRequestService;

    @Override
    public WorkflowDefinition provide(List<String> parameters) {
        WorkflowDefinition definition = null;
        if (parameters.isEmpty()) {
            throw new FatalProcessingException("Wrong number of parameters passed");
        } else {
            String workflowDefinitionId = parameters.get(0);

            definition = equipmentRequestService.getWorkflowDefinitionById(workflowDefinitionId);
        }

        return definition;
    }
}