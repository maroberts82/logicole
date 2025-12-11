package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Accountability extends PersistedEntity {
    public String accountabilityCode;
    public String accountabilityDescription;
}
