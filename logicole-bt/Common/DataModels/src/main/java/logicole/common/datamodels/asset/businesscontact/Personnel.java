package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Personnel {
    public String personnelId;
    public MonetaryValue laborRate;
    public Contact contact = new Contact();
    public Address address;
}