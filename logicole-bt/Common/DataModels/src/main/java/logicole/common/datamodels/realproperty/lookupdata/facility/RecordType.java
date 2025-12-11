package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordType extends PersistedEntity implements IReferencedData {
    public String code;
    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public RecordTypeRef getRef() {
        RecordTypeRef ref = new RecordTypeRef();
        ref.id = getId();
        ref.code = code;
        ref.name = name;
        return ref;
    }
}
