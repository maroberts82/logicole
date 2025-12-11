package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class MedicalEquipmentLoanedEquipment {
    public Boolean isRenewed;
    public Integer loanDays;
    public String loanedBy;

    public AssetRef assetRef;

    @LcJsonFormatDate
    public Date lastInspectionDate;
    @LcJsonFormatDate
    public Date loanStartDate;
    @LcJsonFormatDate
    public Date expectedReturnDate;
    @LcJsonFormatDate
    public Date actualReturnDate;
}
