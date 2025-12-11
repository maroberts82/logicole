package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.ITreeData;
import logicole.common.general.immutability.ImmutableArrayList;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class StorageLocation extends PersistedEntity implements IReferencedData, ITreeData<String> {

    public String name;
    public String description;
    public String building;
    public String room;
    public Address address;
    public Contact pointOfContact;
    public LocationTypeRef locationTypeRef;
    public List<Attachment> attachments = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();
    public Boolean hasWifiConnectivity;
    public Boolean isActive;
//    public Boolean isDefault;
    public Boolean isLocked;
    public Boolean countInProgress;
    public Integer squareFootage;
    public Boolean allowItemStorage;
    public InventorySystemRef inventorySystemRef;
  //  public List<InventorySystemRef> managingInventorySystemRefs = new ArrayList<>();;

    public String ancestry;
    public List<String> childIds;
    public String parentId;
    public String hierarchy;

    @Override
    public String getParentId() {
        return this.parentId;
    }

    @Override
    @JsonIgnore
    @BsonIgnore
    public ImmutableArrayList<String> getChildIds() {
        if (this.childIds != null) {
            return new ImmutableArrayList<>(this.childIds);
        } else {
            return new ImmutableArrayList<String>();
        }
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getAncestry() {
        return this.ancestry;
    }

    @Override
    @JsonIgnore
    @BsonIgnore
    public StorageLocationRef getRef() {
        StorageLocationRef ref = new StorageLocationRef();
        ref.id = this.getId();
        ref.parentId = this.parentId;
        ref.name = this.name;
        ref.hierarchy = this.hierarchy;
        ref.allowItemStorage = this.allowItemStorage;
        ref.locationTypeRef = this.locationTypeRef;
        ref.systemRef = this.inventorySystemRef;
       // ref.managingInventorySystemRefs = this.managingInventorySystemRefs;

        return ref;
    }

  /*  @JsonIgnore
    @BsonIgnore
    public boolean systemCanManage(String orgId) {
        return this.managingInventorySystemRefs.stream().anyMatch(o -> o.id.equalsIgnoreCase(orgId));
    } */
}
