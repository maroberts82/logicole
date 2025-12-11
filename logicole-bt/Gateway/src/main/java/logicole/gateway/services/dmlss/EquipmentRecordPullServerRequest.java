package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerRef;
import java.util.Date;

public class EquipmentRecordPullServerRequest extends DmlssServerFunctionRequest {
    public Date startingEquipmentRecordDate;

    EquipmentRecordPullServerRequest(DmlssServerRef dmlssServerRef, EquipmentRecordPullRequest equipmentRecordPullRequest) {
        super(dmlssServerRef, equipmentRecordPullRequest);
    }
}
