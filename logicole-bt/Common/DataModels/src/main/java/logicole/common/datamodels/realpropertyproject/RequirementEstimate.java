package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementEstimate {
    public String itemDescription;  //Line Item Description
    public String itemUom;          //Line Item Unit
    public String itemQuantity;     //Line item Quantity
    public MonetaryValue itemCost;  //Line item unit cost
    public MonetaryValue itemTotal; //Line item Extended Cost
}
