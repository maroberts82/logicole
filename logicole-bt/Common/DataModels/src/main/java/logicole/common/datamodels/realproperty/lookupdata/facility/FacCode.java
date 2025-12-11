package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacCode extends PersistedEntity implements IReferencedData {

    public String code;
    public String name;
    public FacilityCategoryRef facilityCategoryRef;
    public Boolean isRetired;

    @Override
    @BsonIgnore
    @JsonIgnore
    public FacCodeRef getRef() {
        FacCodeRef ref = new FacCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.name = name;
        return ref;
    }
}
