package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12CodeFieldRecord extends PersistedEntity {
    public String name;
    public String type;
    public String title;
    public String description;
}
