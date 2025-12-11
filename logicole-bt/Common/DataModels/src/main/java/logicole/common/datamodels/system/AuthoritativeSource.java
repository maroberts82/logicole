package logicole.common.datamodels.system;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeSource extends PersistedEntity implements IReferencedData {

    public String code;
    public String name;
    public List<String> dataCategories = new ArrayList<>();
    public List<OrganizationRef> scopeNodeRefs = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public AuthoritativeSourceRef getRef() {
        AuthoritativeSourceRef ref = new AuthoritativeSourceRef();
        ref.id = this.getId();
        ref.code = this.code;
        ref.name = this.name;
        return ref;
    }

}
