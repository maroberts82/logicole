package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectBusinessContact {
    public Contact contact;
    public Address address;
    public BusinessContactRef businessContactRef;
    public boolean isBusinessContactDeleted;
}
