package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieContactImportSummary extends COBieImportBase {
    public String orgEmail;
    public String cobieCategoryRole;
    public String organizationName;
    public String phoneNumber;
    public String division;
    public String organizationCode;
    public String pocFirstName;
    public String pocLastName;
    public String streetAddressLine1;
    public String streetAddressLine2;
    public String city;
    public String state;
    public String zipCode;
    public String country;
    public String faxNumber;
    public String unitIdCode;
    public String dmisCode;
    public String organizationTypeName;

    public OrganizationRef managedByNodeRef;
}
