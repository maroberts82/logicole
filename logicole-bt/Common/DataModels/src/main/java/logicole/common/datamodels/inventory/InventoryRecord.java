package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.ControlledInventoryItemCodeRef;
import logicole.common.datamodels.assemblage.AssemblageItemRef;
import logicole.common.datamodels.assemblage.AssemblageRef;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import logicole.common.datamodels.ref.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryRecord extends PersistedEntity implements IReferencedData {


    public EInventoryRecordStatus recordStatus;

    public InventorySystemRef inventorySystemRef;
    public ItemRef itemRef;
    public CatalogRef catalogRef;
    public Boolean allowSplitPack = false;
    public Boolean isHazardous = false;
    public MonetaryValue movingAverageCost;
    public PackageUnit unitOfInventory;
    private Integer queuedForPickQty;
    private Integer queuedForPutQty;
    private Integer onHandQty;
    public SellerRef sellerRef;
    public List<ItemLocation> itemLocations = new ArrayList<>();
    public List<Attachment> attachments = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();
    public AssemblageRef assemblageRef;
    public AssemblageItemRef assemblageItemRef;
    public ControlledInventoryItemCodeRef controlledInventoryItemCodeRef;

    @BsonIgnore // for PT
    public ItemQuantity recordTotalOnHandBalance;

    @BsonIgnore // for PT
    public List<ItemQuantity> locationTotalOnHandBalances;

    public Integer getQueuedForPickQty() {
        return Objects.nonNull(queuedForPickQty) ? queuedForPickQty : 0;
    }

    public void setQueuedForPickQty(Integer queuedForPickQty) {
        this.queuedForPickQty = queuedForPickQty < 0 ? 0 : queuedForPickQty;
    }

    public Integer getQueuedForPutQty() {
        return Objects.nonNull(queuedForPutQty) ? queuedForPutQty : 0;
    }

    public void setQueuedForPutQty(Integer queuedForPutQty) {
        this.queuedForPutQty = queuedForPutQty < 0 ? 0 : queuedForPutQty;
    }

    public Integer getOnHandQty() {
        return Objects.nonNull(onHandQty) ? onHandQty : 0;
    }

    public void setOnHandQty(Integer onHandQty) {
        this.onHandQty = onHandQty < 0 ? 0 : onHandQty;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public InventoryRecordRef getRef() {
        return new InventoryRecordRef(this.getId(), this.recordStatus, this.inventorySystemRef);
    }
}
