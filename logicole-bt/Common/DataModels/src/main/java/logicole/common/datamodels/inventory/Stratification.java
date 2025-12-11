package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Stratification extends PersistedEntity implements IReferencedData {

    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public StratificationRef getRef() {
        return new StratificationRef(this.getId(), name);
    }
}
