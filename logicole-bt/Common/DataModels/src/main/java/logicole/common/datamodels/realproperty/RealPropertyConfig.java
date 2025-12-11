package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RealPropertyConfig extends PersistedEntity {
    public String property;
    public String value;
}
