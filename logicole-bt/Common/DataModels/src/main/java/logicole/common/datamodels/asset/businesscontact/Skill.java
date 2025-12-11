package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Skill extends PersistedEntity implements IReferencedData {
    public String name;
    public String authoritativeCode;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public SkillRef getRef() {
        SkillRef ref = new SkillRef();
        ref.id = this.getId();
        ref.name = this.name;
        ref.authoritativeCode = this.authoritativeCode;
        return ref;
    }
}
