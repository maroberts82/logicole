package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SpecialtyShop extends PersistedEntity implements IReferencedData {
    public String code;
    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public SpecialtyShopRef getRef() {
        SpecialtyShopRef ref = new SpecialtyShopRef(getId(), code, name);
        return ref;
    }

}
