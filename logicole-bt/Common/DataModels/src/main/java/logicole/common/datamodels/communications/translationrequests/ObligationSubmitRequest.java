package logicole.common.datamodels.communications.translationrequests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.finance.FinanceObject;
import logicole.common.datamodels.finance.output.Obligations;
import logicole.common.datamodels.order.order.OrderDTO;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ObligationSubmitRequest extends SubmitRequest {
    public Obligations obligations;
    public FinanceObject financeObject;
    public OrderDTO order;
}
