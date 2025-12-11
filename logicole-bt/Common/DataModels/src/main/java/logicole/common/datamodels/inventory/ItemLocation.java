package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.general.PackageUnit;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemLocation {
    public String itemLocationIdentifier;    //  Not an _id
    public StorageLocationRef locationRef;
    public Boolean isResaleLocation = false;
    public Boolean isLocked = false;
    public Boolean isActive = true;
    public EInventoryTransferDirection inventoryTransferDirection = EInventoryTransferDirection.IN_AND_OUT;
    public int maximumQty; //maximum qty allowed at this item location
    public PackageUnit unitOfInventory;
    public List<ItemStorage> itemStorage;
    @BsonIgnore // for PT
    public ItemQuantity locationTotalOnHandBalance;
    public boolean isPrimaryLocation = false;


}
