package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentMountingType extends PersistedEntity {
    public Integer equipMountingTypeCd;
    public String equipMountingTypeTx;

}
