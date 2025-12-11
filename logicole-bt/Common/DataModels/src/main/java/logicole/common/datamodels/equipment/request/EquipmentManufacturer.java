package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentManufacturer extends PersistedEntity {

    public String organizationNm;
    public Integer externalOrgSerial;
    public String centrallyManagedInd;
    public String lastRevisionDt;
    public String lastRevisionUserId;
    public String deleteInd;

}
