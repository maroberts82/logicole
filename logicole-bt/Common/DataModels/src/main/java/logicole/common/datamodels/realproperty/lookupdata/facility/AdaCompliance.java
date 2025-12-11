package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AdaCompliance extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public AdaComplianceRef getRef() {
        AdaComplianceRef ref = new AdaComplianceRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
