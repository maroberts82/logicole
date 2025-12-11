package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.gateway.services.equipment.EquipmentRecordService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EquipmentRecordPullServerProcessor extends DmlssServerFunctionProcessor {
    @Inject
    EquipmentRecordService equipmentRecordService;

    @Override
    public DmlssServerFunctionRequest executeSpecificFunctionality(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        EquipmentRecordPullServerRequest equipmentRecordPullServerRequest = (EquipmentRecordPullServerRequest) dmlssServerFunctionRequest;
        DmlssServerFunction dmlssServerFunction = dmlssService.getDmlssServerFunction(dmlssServerFunctionRequest.dmlssServerRef.id, dmlssServerFunctionRequest.dmlssFunctionRequest.dmlssFunctionDefinition.id);

        equipmentRecordPullServerRequest.startingEquipmentRecordDate = dmlssServerFunction.serverConfiguration.startingPullDate;

        equipmentRecordService.loadDmlssEquipmentRecordData(equipmentRecordPullServerRequest);
        return equipmentRecordPullServerRequest;
    }

}
