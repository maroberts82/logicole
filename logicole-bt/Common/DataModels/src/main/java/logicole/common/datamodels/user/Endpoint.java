package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Endpoint extends PersistedEntity implements IReferencedData, NamedItem {


    public String businessMethod;
    public List<String> parameters;
    public String userMessage;
    public String logMessage;
    public boolean saveResultInHistory;
    public String functionalArea;
    public boolean saveParamtersInHistory;

    @Override
    @BsonIgnore
    @JsonIgnore
    public EndpointRef getRef() {
        EndpointRef ref = new EndpointRef();
        ref.id = getId();
        ref.name = this.businessMethod;
        ref.businessMethod = this.businessMethod;
        return ref;
    }

    @Override
    public String getName() {
        return businessMethod;
    }

}
