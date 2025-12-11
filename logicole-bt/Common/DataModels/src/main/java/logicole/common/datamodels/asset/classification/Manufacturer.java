package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Manufacturer extends PersistedEntity implements IReferencedData {
    public OrganizationRef managedByNodeRef;
    public String manufacturerName;
    public Boolean isActive;
    public Boolean isActiveInEcri;
    public String phoneNumber;
    public String secondaryPhoneNumber;
    public String faxNumber;
    public String emailAddress;
    public String website;
    public String manufacturerCode;
    public String dunsCode;
    public String dunsPlus4;
    public String cageCode;
    public Address address = new Address();
    @LcJsonFormatDate
    public Date updatedDateTime;
    public String updatedBy;
    public ManufacturerRef previousManufacturerRef;
    public ManufacturerRef currentManufacturerRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ManufacturerRef getRef() {
        return new ManufacturerRef(getId(), manufacturerName, manufacturerCode);
    }
}
