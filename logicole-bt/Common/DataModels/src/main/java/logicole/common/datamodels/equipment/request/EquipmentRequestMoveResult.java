package logicole.common.datamodels.equipment.request;

import java.util.ArrayList;
import java.util.List;

public class EquipmentRequestMoveResult {
    public List<CheckNerResult> results = new ArrayList<>();
    public List<String> updatedNerIds = new ArrayList<>();
}
