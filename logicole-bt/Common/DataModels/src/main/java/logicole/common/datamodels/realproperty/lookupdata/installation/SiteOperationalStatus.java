package logicole.common.datamodels.realproperty.lookupdata.installation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteOperationalStatus extends PersistedEntity implements IReferencedData {

    public String code;
    public String title;
    public String definition;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SiteOperationalStatusRef getRef() {
        SiteOperationalStatusRef ref = new SiteOperationalStatusRef();
        ref.id = getId();
        ref.code = code;
        ref.title = title;
        ref.definition = definition;
        return ref;
    }
}
