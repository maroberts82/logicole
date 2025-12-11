package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BusinessContact extends PersistedEntity implements IReferencedData {

    public String name;
    public List<EBusinessContactType> types = new ArrayList<>();
    public Boolean isActive;
    public List<Contact> contacts = new ArrayList();
    public Address address = new Address();
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
    public List<Services> services = new ArrayList();
    public List<Note> notes = new ArrayList<>();
    public boolean isGovernmentAgency;   // TODO: Drop it after migration code fixed..
    public boolean isQualityAssuranceOrganization;
    public Integer qualityControlPercent;
    public Integer qualityAssurancePercent;

    @Override
    @JsonIgnore
    @BsonIgnore
    public BusinessContactRef getRef() {
        return new BusinessContactRef(getId(), name, types, isActive);
    }
}
