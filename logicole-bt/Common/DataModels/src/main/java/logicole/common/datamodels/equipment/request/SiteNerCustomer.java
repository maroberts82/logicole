package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.PersistedEntity;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class SiteNerCustomer extends PersistedEntity {

    public String custodianFirstName;
    public String custodianLastName;
    public String custodianPhoneNum;
    public String customerId;
    public String customerName;
    public Integer customerSerial;
    public String siteDodaac;
    @BsonIgnore
    public String deleteInd;

}
