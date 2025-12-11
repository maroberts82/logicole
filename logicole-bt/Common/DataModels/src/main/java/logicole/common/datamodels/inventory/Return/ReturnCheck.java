package logicole.common.datamodels.inventory.Return;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ReturnCheck {
    public String checkFrom;
    @LcJsonFormatDate
    public Date checkDate;
    public Float amount;
    public String checkNumber;
    public String comments;
}

