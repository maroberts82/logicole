package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PermitType extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public PermitTypeRef getRef() {
        PermitTypeRef result=  new PermitTypeRef();
        result.id = getId();
        result.name = name;
        return result;
    }
}