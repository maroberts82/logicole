package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItemStatusCode extends PersistedEntity {
    public String statusCode;
    public String statusDescription;
}
