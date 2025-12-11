package logicole.common.datamodels.general.tree;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.HierData;
import logicole.common.datamodels.general.ITreeData;
import logicole.common.general.immutability.ImmutableArrayList;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.HashMap;
import java.util.List;

public class PersistedNode extends PersistedEntity implements ITreeData<String>  {
    private String name;
    private Versioned<TreeLocation> treeLocation;
    private HashMap<String, HierData> hDataMap = new HashMap<>();


    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @BsonIgnore
    @JsonIgnore
    public TreeLocation getCurrentTreeLocation(){
        if (getTreeLocation() == null) return null;
        return getTreeLocation().current;
    }

    @BsonIgnore
    @JsonIgnore
    public void setCurrentTreeLocation(VersionRef versionRef, TreeLocation treeLocation){
        if (this.treeLocation == null) {
            setTreeLocation(new Versioned<>(versionRef, treeLocation));
        }else {
            this.treeLocation.setCurrent(versionRef, treeLocation);
        }
    }



    @BsonIgnore
    public String getAncestry() {
        Versioned<TreeLocation> treeLocation = getTreeLocation();
        if (treeLocation == null) return null;
        if (treeLocation.current == null) return null;
        return this.getTreeLocation().current.getAncestry();
    }

    @BsonIgnore
    public String getParentId() {
        Versioned<TreeLocation> treeLocation = getTreeLocation();
        if (treeLocation == null) return null;
        if (treeLocation.current == null) return null;
        return this.getTreeLocation().current.getParentId();
    }

    public HashMap<String, HierData> gethDataMap() {
        return hDataMap;
    }

    public void sethDataMap(HashMap<String, HierData> hDataMap) {
        this.hDataMap = hDataMap;
    }

    @BsonIgnore
    @JsonIgnore
    public ImmutableArrayList<String> getChildIds() {
        Versioned<TreeLocation> treeLocation = getTreeLocation();
        if (treeLocation == null) return new ImmutableArrayList<>();
        if (treeLocation.current == null) new ImmutableArrayList<>();
        return this.getTreeLocation().current.getChildIds();
    }

    public Versioned<TreeLocation> getTreeLocation() {
        return treeLocation;
    }

    public void setTreeLocation(Versioned<TreeLocation> treeLocation) {
        this.treeLocation = treeLocation;
    }

    @BsonIgnore
    @JsonProperty("childIds")
    public List<String> getChildIdList(){
        return getChildIds().asList();
    }

    @BsonIgnore
    @JsonIgnore
    public TreeLocation getPriorTreeLocation() {
        if (treeLocation.history.isEmpty()) return null;
        return treeLocation.history.get(Integer.toString(treeLocation.versionRef.versionNumber-1));
    }
}
