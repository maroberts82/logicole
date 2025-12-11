package logicole.common.datamodels.sale.fulfillment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.delivery.DueOut;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ManualFulfillmentDTO {
    public String enterpriseProductIdentifier;
    public String productDescription;
    public String packageUnitDescription;
    public Integer availableInventoryQuantity;
    public Integer onHandQuantity;
    public List<DueOut> buyerGroups = new ArrayList<>();
    public Boolean isBackOrderRelease;
}
