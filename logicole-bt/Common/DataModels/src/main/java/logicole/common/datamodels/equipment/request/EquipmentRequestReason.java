package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentRequestReason extends PersistedEntity {
    
    public String id;
    public String code;
    public String mask;
    public String name;    

}
