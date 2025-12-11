package logicole.common.datamodels.asset.management;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class EquipmentItemsLoanInformation {
    public Boolean isRenewed;

    public String loanByFirstName;
    public String loanByLastName;

    @LcJsonFormatDate
    public Date lastInspectionDate;
    @LcJsonFormatDate
    public Date loanEndDate;
    @LcJsonFormatDate
    public Date loanStartDate;
    @LcJsonFormatDate
    public Date reminderDate;
}
