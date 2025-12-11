package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class CurrentUser implements IReferencedData {
    public UserProfile profile;
    public List<String> effectiveEndpoints = new ArrayList<>();
    public List<String> states = new ArrayList<>();
    public List<String> elements = new ArrayList<>();
    public List<OrganizationRef> accessToNodes = new ArrayList<>();

    @Override
    @JsonIgnore
    @BsonIgnore
    public CurrentUserBtRef getRef() {
        CurrentUserBtRef ref = new CurrentUserBtRef();
        ref.id = this.profile.getId();
        ref.fullName = this.profile.getFullName();
        ref.pkiDn = this.profile.pkiDn;
        ref.currentOrgId = this.profile.currentNodeRef.id;
        ref.orgTypeId = this.profile.nodeTypeRef.id;
        ref.organizationRef = this.profile.currentNodeRef;
        return ref;
    }
}
