package logicole.common.datamodels.dmlss.transactionhistory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LegacyTransactionCode extends PersistedEntity {
    public String transactionCode;
    public String transactionCodeDescription;
}
