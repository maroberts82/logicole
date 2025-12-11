package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityOrgFunctionRef;

import java.util.ArrayList;
import java.util.List;

public class FacilityBusinessContact {
    public BusinessContactRef businessContactRef;
    public String contactId;
    public FacilityOrgFunctionRef facilityOrgFunctionRef;
}
