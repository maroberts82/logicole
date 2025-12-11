package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckNerResult extends PersistedEntity {
    public String runName;
    public String result;

    public CheckNerResult() {
    }

    public CheckNerResult(String runName, String result) {
        this.runName = runName;
        this.result = result;
    }
}
