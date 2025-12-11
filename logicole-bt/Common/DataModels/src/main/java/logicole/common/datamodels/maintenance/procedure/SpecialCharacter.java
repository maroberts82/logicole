package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SpecialCharacter extends PersistedEntity {
    public String symbol;
    public String description;
    public String unicodeCodePoint;
}
