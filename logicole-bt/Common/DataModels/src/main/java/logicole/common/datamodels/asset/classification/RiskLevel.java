package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RiskLevel extends PersistedEntity {
    public Integer code;
    public String text;
}
