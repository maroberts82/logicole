package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SoftwareCompany extends PersistedEntity implements IReferencedData {

    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SoftwareCompanyRef getRef() {
        SoftwareCompanyRef ref = new SoftwareCompanyRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
