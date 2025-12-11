package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class InstrumentType extends PersistedEntity implements IReferencedData {
    public String code;
    public String name;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public InstrumentTypeRef getRef() {
        InstrumentTypeRef ref = new InstrumentTypeRef();
        ref.id = getId();
        ref.code = code;
        ref.name = name;
        return ref;
    }
}
