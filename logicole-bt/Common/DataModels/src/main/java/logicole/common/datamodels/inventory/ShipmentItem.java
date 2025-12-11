package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ShipmentItem {
    public String id;
    public String itemId;
    public String itemDescription;
    public Integer quantity;
    public String unitOfSale;
    public String documentNumber;
    public Boolean isHazardous;
    public Boolean requiresSignatureTally;
    public Boolean isRefrigerated;
    public Boolean isFrozen;
}
