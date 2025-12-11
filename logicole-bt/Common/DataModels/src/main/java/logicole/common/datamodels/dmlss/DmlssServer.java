package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssServer extends PersistedEntity implements IReferencedData {
    public String dodaac;
    public String hostname;
    public  String ip;
    public List<DmlssServerFunction> dmlssServerFunctions = new ArrayList<>();
    public DmlssServerConnectivityResult lastConnectivityResult;

    @Override
    @BsonIgnore
    @JsonIgnore
    public DmlssServerRef getRef() {
        DmlssServerRef ref = new DmlssServerRef();
        ref.id = getId();
        ref.dodaac = dodaac;
        ref.hostname = hostname;
        ref.ip = ip;
        return ref;
    }
}
