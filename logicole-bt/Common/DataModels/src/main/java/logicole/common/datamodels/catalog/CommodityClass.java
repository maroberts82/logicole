package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class CommodityClass extends PersistedEntity implements IReferencedData {
    public String name;
    public String type;
    public String milServiceId; //will be replaced by nodeRef in future.
    public String nodeType;

    @Override
    @BsonIgnore
    @JsonIgnore
    public CommodityClassRef getRef() {
        CommodityClassRef ref = new CommodityClassRef();
        ref.id = getId();
        ref.name = name;
        ref.type = type;
        return ref;
    }
}
