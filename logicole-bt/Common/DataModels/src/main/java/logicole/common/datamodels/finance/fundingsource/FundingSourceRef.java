package logicole.common.datamodels.finance.fundingsource;

import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.Objects;

public class FundingSourceRef extends ReferenceObject {
    public String name;
    public EFundingSourceType type;
    public EFundingSourceSubType subType;
    public FinancialSystemRef financialSystemRef;
    public SLOA sloa;
    @LcJsonFormatDate
    public Date beginDate;
    @LcJsonFormatDate
    public Date endDate;
    public OrganizationRef owningOrg;
    public String availableBalanceCalculation;
    public String association;
    @BsonIgnore
    public EFundingStatus status;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FundingSourceRef that = (FundingSourceRef) o;
        return Objects.equals(name, that.name) && type == that.type && subType == that.subType && Objects.equals(financialSystemRef, that.financialSystemRef) && Objects.equals(sloa, that.sloa) && Objects.equals(beginDate, that.beginDate) && Objects.equals(endDate, that.endDate) && Objects.equals(owningOrg, that.owningOrg) && Objects.equals(availableBalanceCalculation, that.availableBalanceCalculation) && Objects.equals(association, that.association) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, type, subType, financialSystemRef, sloa, beginDate, endDate, owningOrg, availableBalanceCalculation, association, status);
    }
}
