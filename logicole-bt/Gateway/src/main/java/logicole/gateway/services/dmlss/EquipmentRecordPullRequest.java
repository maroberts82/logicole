package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

public class EquipmentRecordPullRequest extends DmlssFunctionRequest {
    public EquipmentRecordPullRequest(RecurringFunction recurringFunction) {
        super(EDmlssFunctionDefinition.EQUIPMENT_RECORD_PULL, recurringFunction);
    }
}
