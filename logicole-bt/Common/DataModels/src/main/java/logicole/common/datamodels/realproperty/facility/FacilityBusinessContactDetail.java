package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityOrgFunctionRef;

import java.util.ArrayList;
import java.util.List;

public class FacilityBusinessContactDetail {
    public List<Contact> contacts = new ArrayList<>();
    public Address address;
    public BusinessContactRef businessContactRef;
    public FacilityOrgFunctionRef facilityOrgFunctionRef;
    public boolean isDeleted;
}
