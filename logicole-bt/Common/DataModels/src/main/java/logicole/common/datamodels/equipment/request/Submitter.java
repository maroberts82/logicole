package logicole.common.datamodels.equipment.request;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Submitter {
    public String userId;
    public String firstName;
    public String lastName;
    public String phoneNumber;
    public String email;
    public String dodaac;
    public String serviceCode;
    public String regionCode;
    public OrganizationRef nodeRef;
}