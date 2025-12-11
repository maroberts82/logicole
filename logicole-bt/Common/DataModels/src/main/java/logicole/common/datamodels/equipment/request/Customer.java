package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Customer {
    public String id;
    public String custodianFirstName;
    public String custodianLastName;
    public String custodianPhoneNum;
    public String customerId;
    public String customerName;
    public Integer customerSerial;
    public String siteDodaac;
}
