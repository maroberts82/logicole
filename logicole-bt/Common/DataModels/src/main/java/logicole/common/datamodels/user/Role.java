package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Role extends PersistedEntity implements IReferencedData {

    public String name;
    public List<PermissionRef> assignedPermissions = new ArrayList<>();
    public List<Role> roles = new ArrayList<>();
    public String functionalArea;
    public String description;
    public Date updatedDate;
    public String updatedBy;
    public Boolean systemRole;
    public Boolean isActive;
    public List<OrganizationTypeRef> nodeTypeRefs = new ArrayList<>();


    @Override
    @BsonIgnore
    @JsonIgnore
    public RoleRef getRef() {
        RoleRef ref = new RoleRef();
        ref.id = getId();
        ref.name = name;
        ref.isActive = isActive;
        return ref;
    }
}