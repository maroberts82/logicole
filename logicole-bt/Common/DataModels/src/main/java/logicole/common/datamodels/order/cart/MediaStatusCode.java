package logicole.common.datamodels.order.cart;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MediaStatusCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public boolean isCentrallyManaged;

    @Override
    @JsonIgnore
    @BsonIgnore
    public MediaStatusCodeRef getRef() {
        MediaStatusCodeRef ref = new MediaStatusCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;

        return ref;
    }
}
