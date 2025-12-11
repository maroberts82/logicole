package logicole.common.datamodels.communications;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessCode extends PersistedEntity {
    public String code;
    public String description;
    public Boolean reviewable;
}
