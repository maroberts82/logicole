package logicole.common.datamodels.inventory.Return;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ReturnDestruction {
    public String method;
    @LcJsonFormatDate
    public Date destructDate;
    public Float cost;
    public String status;
    public String comments;
}
