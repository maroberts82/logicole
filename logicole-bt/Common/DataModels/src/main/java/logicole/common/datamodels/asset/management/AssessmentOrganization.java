package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssessmentOrganization extends PersistedEntity implements IReferencedData {
    
    public String assessorName;
    public String divisionName;
    public Address address;
//    public Contact contact;
    public String phoneNumber;
    public String faxNumber;
    public String email;
    public OrganizationRef siteRef;
    
    @Override
    @JsonIgnore
    @BsonIgnore
    public AssessmentOrganizationRef getRef() {
        AssessmentOrganizationRef ref = new AssessmentOrganizationRef(getId(), assessorName, divisionName);
        return ref;
    }
    
}
