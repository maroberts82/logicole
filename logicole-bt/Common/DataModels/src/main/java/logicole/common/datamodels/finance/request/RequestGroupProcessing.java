package logicole.common.datamodels.finance.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.finance.response.CommonFinanceResponse;
import logicole.common.datamodels.order.order.OrderDTO;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestGroupProcessing {
    public RequestGroup requestGroup;
    public EBusinessEventType eventType;
    public String sourceType;
    public CommonFinanceResponse commonFinanceResponse;
    public OrderDTO order;
}
