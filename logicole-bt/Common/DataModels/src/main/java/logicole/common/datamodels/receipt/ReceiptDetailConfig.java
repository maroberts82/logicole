package logicole.common.datamodels.receipt;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReceiptDetailConfig extends PersistedEntity {
    public String property;
    public String value;
}
