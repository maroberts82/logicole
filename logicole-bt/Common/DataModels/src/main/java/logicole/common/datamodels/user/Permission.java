package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Permission extends PersistedEntity implements IReferencedData {

    public String name = null;
    public String functionalArea = null;
    public String description = null;
    public Date updatedDate = null;
    public String updatedBy = null;
    public List<EndpointRef> endpointRefs;
    public List<StateRef> stateRefs;
    public List<ElementRef> elementRefs;
    public List<BiReportRef> reportRefs;

    @Override
    @BsonIgnore
    @JsonIgnore
    public PermissionRef getRef() {
        PermissionRef ref = new PermissionRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
