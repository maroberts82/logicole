package logicole.common.datamodels.realproperty.lookupdata.installation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstallationOperationalStatus extends PersistedEntity implements IReferencedData {

    public String code;
    public String title;
    public String definition;

    @Override
    @BsonIgnore
    @JsonIgnore
    public InstallationOperationalStatusRef getRef() {
        InstallationOperationalStatusRef ref = new InstallationOperationalStatusRef();
        ref.id = getId();
        ref.code = code;
        ref.title = title;
        ref.definition = definition;
        return ref;
    }
}
