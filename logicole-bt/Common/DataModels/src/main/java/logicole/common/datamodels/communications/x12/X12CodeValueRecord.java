package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12CodeValueRecord extends PersistedEntity {
    public String fieldName;
    public String code;
    public String title;
}
