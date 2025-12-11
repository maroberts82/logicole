package logicole.common.datamodels.delivery;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DeliveryListDTO {
    public String id = "";
    public String buyerName;
    @LcJsonFormatDate
    public Date createdDate;
    public String listName;
    public List<DeliveryList> deliveryLists = new ArrayList<>();
}
