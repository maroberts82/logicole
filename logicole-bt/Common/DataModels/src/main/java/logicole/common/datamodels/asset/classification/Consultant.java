package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.UserProfileRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Consultant extends PersistedEntity implements IReferencedData {
    public Boolean isActive;

    public String email;
    public String phoneNumber;

    public List<ModalityRef> modalityRefs = new ArrayList<>();
    public OrganizationRef managedByNodeRef;
    public UserProfileRef userProfileRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ConsultantRef getRef() {
        ConsultantRef ref = new ConsultantRef();
        ref.email = this.email;
        ref.id = this.getId();
        ref.phoneNumber = this.phoneNumber;
        ref.userProfileRef = this.userProfileRef;

        return ref;
    }
}
