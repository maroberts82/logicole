package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String name;
    public String description;
    public Boolean isDod;

    @Override
    @JsonIgnore
    @BsonIgnore
    public OrganizationCodeRef getRef() {
        OrganizationCodeRef result = new OrganizationCodeRef();
        result.id = getId();
        result.code = code;
        result.name = name;
        result.description = description;
        return result;
    }
}
