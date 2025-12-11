package logicole.common.datamodels.asset.maintenance;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class Validation {
    public String validator;
    @LcJsonFormatDate
    public Date validationDate;
}
