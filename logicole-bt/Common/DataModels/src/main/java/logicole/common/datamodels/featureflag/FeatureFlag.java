package logicole.common.datamodels.featureflag;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;

import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FeatureFlag extends PersistedEntity implements IReferencedData {
    public String name;
    public String description;
    public Boolean isEnabled = false;
    // @LcJsonFormatDate
    public Date startDate;
    // @LcJsonFormatDate
    public Date endDate;
    public List<OrganizationRef> excludeOrganizations = new ArrayList<>();
    public List<OrganizationRef> includeOrganizations = new ArrayList<>();

    public List<PermissionRef> permissionRefList = new ArrayList<>();
    public List<RoleRef> roleRefList = new ArrayList<>();
    public List<StateRef> stateRefList = new ArrayList<>();
    public List<ElementRef> elementRefList = new ArrayList<>();
    public List<EndpointRef> endpointRefList = new ArrayList<>();
 
   
    @Override
    @BsonIgnore
    @JsonIgnore
    public FeatureFlagRef getRef() {
        FeatureFlagRef ref = new FeatureFlagRef();
        ref.id = this.getId();
        ref.name = this.name;
        return ref;
    }

    @BsonIgnore
    @JsonIgnore
    public List<String> getRoleRefIdList() {
        List<String> ids = new ArrayList<>();
        if (Objects.nonNull(this.roleRefList))  {
            ids = this.roleRefList.stream().map(r -> r.id).collect(Collectors.toList());
        }
        return ids;
    }
}
