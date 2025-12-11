package logicole.common.datamodels.general;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.organization.OrganizationRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class HierData implements Comparable<HierData> {
    public String id = UUID.randomUUID().toString();
    public EHDataType dataType;

    public OrganizationRef containingNodeRef;
    public HierSourceData hierSourceData;

    public Map<String, HierDataOverride> hierDataOverrides = new HashMap<>();
    public String localJson;

    public HierData(){
    }

    public HierData(EHDataType hDataType, OrganizationRef containingNodeRef){
        this.dataType = hDataType;
        this.containingNodeRef = containingNodeRef;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HierData hierData = (HierData) o;
        return id.equals(hierData.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "HierData{" +
                ", dataType=" + dataType +
                ", containingNode=" + containingNodeRef +
                ", hierSourceData=" + hierSourceData +
                ", localJson=" + localJson +
                '}';
    }

    @BsonIgnore
    @JsonIgnore
    public boolean isSource() {
        return localJson != null;
    }

    @BsonIgnore
    @JsonIgnore
    public String getJsonData(){
        if (localJson != null) return localJson;
        if (hierSourceData == null) return null;
        return hierSourceData.sourceJson;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public int compareTo(HierData o) {
        return o.id.equals(this.id) ? 0 : 1;
    }
}
