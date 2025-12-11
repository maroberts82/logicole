package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;


@JsonIgnoreProperties(ignoreUnknown = true)
public class Priority extends PersistedEntity {
    public String id;
    public String code;
    public String designator;
    public String value;
}