package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CallNumRange extends PersistedEntity {
    public String id;
    public Integer sequenceNumber;
    public Integer patternNumber;
    public String callNumber;
}
