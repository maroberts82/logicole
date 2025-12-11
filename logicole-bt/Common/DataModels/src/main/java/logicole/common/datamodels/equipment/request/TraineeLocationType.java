package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TraineeLocationType extends PersistedEntity {

    public String trainingLocationTypeCd;
    public String trainingLocationTypeTx;
}
