package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MainAccountCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;

    @Override
    @JsonIgnore
    @BsonIgnore
    public MainAccountCodeRef getRef() {
        MainAccountCodeRef result = new MainAccountCodeRef();
        result.id = getId();
        result.code = code;
        result.name = description;
        return result;
    }
}
