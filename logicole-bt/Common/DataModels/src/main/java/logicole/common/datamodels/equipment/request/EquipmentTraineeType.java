package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentTraineeType extends PersistedEntity {
    public String id;
    public String equipTraineeTypeCd;
    public String equipTraineeTypeTx;
}
