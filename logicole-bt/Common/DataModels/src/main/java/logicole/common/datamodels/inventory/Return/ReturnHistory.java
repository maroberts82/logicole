package logicole.common.datamodels.inventory.Return;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ReturnHistory {
    public String updatedBy;
    @LcJsonFormatDate
    public Date updatedDate;
    public ReturnStatusRef updatedStatusRef = new ReturnStatusRef();
}
