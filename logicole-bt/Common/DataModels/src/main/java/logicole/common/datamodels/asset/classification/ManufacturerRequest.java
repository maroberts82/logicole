package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.general.Address;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ManufacturerRequest extends BaseClassificationEntity {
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
    public ManufacturerRef previousManufacturerRef;
}
