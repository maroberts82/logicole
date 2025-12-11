package logicole.common.datamodels.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Configuration extends PersistedEntity {
    public String property;
    public String value;

    public Configuration(){};

    public Configuration(String propertyName, Object propertyValue) {
        this.property = propertyName;
        this.value = propertyValue.toString();
    }
}
