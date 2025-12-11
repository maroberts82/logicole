package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class MedicalEquipmentLoanedDurableMaterial {
    public Boolean isRenewed;
    public Integer loanDays;
    public Integer quantity;
    public MonetaryValue uopPrice;
    public String itemDescription;
    public String itemId;
    public String loanedBy;

    @LcJsonFormatDate
    public Date actualReturnDate;
    @LcJsonFormatDate
    public Date expectedReturnDate;
    @LcJsonFormatDate
    public Date loanStartDate;
}
