package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ManufacturerContact extends PersistedEntity {
    public String manufacturerId;
    public OrganizationRef managedByNodeRef;
    public EManufacturerContactType contactType;
    public String firstName;
    public String lastName;
    public String title;
    public String address1;
    public String address2;
    public String city;
    public String state;
    public String zip;
    public String country;
    public String phone;
    public String fax;
    public String email;
    public List<Note> notes = new ArrayList<>();
}
