package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssExtraItem implements Serializable {
    private static final long serialVersionUID = 1L;
    public String itemDescription;
    public String catalogNumber;
    public String unitOfPurchase;
    public Float unitCost;
    public Integer quantity;
    public String type;
}
