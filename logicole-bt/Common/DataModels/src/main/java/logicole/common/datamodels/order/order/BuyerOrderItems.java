package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BuyerOrderItems {
    public List<String> exceptions = new ArrayList<>();
    public List<OrderItem> items = new ArrayList<>();
    public String buyerName;
    public String buyerId;
}
