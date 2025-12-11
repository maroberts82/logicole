package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.PackageUnit;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PotentialExcess {
    public String  inventoryRecordId;
    public InventorySystemRef inventorySystemRef;
    public String  itemId;
    public String  itemDescription;
    public String  enterpriseProductIdentifier;
    public MonetaryValue unitOfInventoryPrice;
    public PackageUnit unitOfInventory;
    public Boolean isHazardousMaterial;
    public List<PotentialExcessItemLoc> itemLocations = new ArrayList();
}
