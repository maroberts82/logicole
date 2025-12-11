package logicole.common.datamodels.inventory.Return;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ReturnPickup {
    public String pocLastName;
    public String pocFirstName;
    public String pocPhone;
    public String pocEmail;
    @LcJsonFormatDate
    public Date pickupDate;
    public String comments;
    public String referenceDoc;
}
