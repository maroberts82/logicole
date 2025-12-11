package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssCustomer implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id;
    public String custodianFirstName;
    public String custodianLastName;
    public String custodianPhoneNum;
    public String customerID;
    public String customerName;
    public Integer customerSerial;
    public String siteDodaac;
}
