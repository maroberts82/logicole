package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ordering.PurchasingStatusDTO;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchasingStatus {
    public String user;
    public String statusDescription;
    public PurchasingStatusDTO purchasingStatusDTO;
}
