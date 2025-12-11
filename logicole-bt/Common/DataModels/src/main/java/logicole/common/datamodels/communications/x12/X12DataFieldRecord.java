package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12DataFieldRecord extends PersistedEntity {
    public String name;
    public String type;
    public Integer maxLength;
    public Integer minLength;
    public String info;
    public Integer implicitDecimals;
}
