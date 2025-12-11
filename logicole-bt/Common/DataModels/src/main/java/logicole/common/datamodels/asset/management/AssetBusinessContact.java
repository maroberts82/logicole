package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;

import java.util.ArrayList;
import java.util.List;

public class AssetBusinessContact {
    public List<Contact> contacts = new ArrayList<>();
    public Address address;
    public BusinessContactRef businessContactRef;
}
