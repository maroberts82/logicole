package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementFundingSource extends PersistedEntity implements IReferencedData {
    public String code;

    @Override
    @BsonIgnore
    @JsonIgnore
    public RequirementFundingSourceRef getRef() {
        RequirementFundingSourceRef ref = new RequirementFundingSourceRef();
        ref.id = getId();
        ref.code = code;
        return ref;
    }
}
