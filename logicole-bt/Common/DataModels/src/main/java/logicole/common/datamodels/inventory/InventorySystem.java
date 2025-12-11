package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventorySystem extends PersistedEntity implements IReferencedData {
    public String name;
    public String description;
    public OrganizationRef nodeRef;
    public EStockOwnership materialOwnershipType;
    public EValuationMethod valuationMethod;
    public ELevelingMethod defaultLevelingMethod = ELevelingMethod.DAYS_OF_STOCK;
    public ELevelingType defaultLevelingType = ELevelingType.SYSTEM;
    public EInventoryMethod inventoryMethod = EInventoryMethod.ORDER_QTY;
    public Integer defaultInventoryDays = 7;
    public Contact pointOfContact;
    public StorageLocationRef defaultLocationRef;
    public Boolean isActive;
    public Integer operatingLevelDays;
    public Integer safetyLevelDays;
    public Boolean verifyReceipt;
    public ESystemType systemType;
    public PickListLayout pickListLayout = new PickListLayout();
    public String inventoryPlanningConfiguration;

    @Override
    @BsonIgnore
    @JsonIgnore
    public InventorySystemRef getRef() {
       return new InventorySystemRef(this.getId(), this.name, this.nodeRef.id, this.nodeRef.nodeIdentifier);
    }

    @BsonIgnore
    @JsonIgnore
    public int getAncestryPosition() {
        return this.nodeRef.ancestry.indexOf(this.nodeRef.id);
    }




}
