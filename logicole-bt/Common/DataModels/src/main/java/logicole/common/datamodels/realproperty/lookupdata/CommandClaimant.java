package logicole.common.datamodels.realproperty.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommandClaimant extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;
    public String service;
    public String reportingComponentCode;

    @Override
    @BsonIgnore
    @JsonIgnore
    public CommandClaimantRef getRef() {
        CommandClaimantRef ref = new CommandClaimantRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
