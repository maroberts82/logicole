package logicole.common.datamodels.realproperty.lookupdata.installation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReportingComponent extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ReportingComponentRef getRef() {
        ReportingComponentRef ref = new ReportingComponentRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
