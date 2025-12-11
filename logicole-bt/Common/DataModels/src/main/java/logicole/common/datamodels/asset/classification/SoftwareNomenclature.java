package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SoftwareNomenclature extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public SoftwareNomenclatureRef getRef() {
        SoftwareNomenclatureRef ref = new SoftwareNomenclatureRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
