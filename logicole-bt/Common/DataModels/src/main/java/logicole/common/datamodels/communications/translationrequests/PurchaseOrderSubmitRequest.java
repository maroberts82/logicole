package logicole.common.datamodels.communications.translationrequests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.order.order.ExternalVendor;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.sale.seller.CustomerContract;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderSubmitRequest extends SubmitRequest {
    public OrderDTO order;
    public OrderObject orderObject;
    public CustomerContract customerContract;
    public ExternalVendor externalVendor;
    public List<String> orderItemFundCodes = new ArrayList<>();
    public DmlssHost dmlssHost;
}
