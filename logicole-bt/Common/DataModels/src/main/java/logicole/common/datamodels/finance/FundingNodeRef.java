package logicole.common.datamodels.finance;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FundingNodeRef extends ReferenceObject {
    public List<FundingSourceRef> fundingSourceRefs = new ArrayList<>();
    public MonetaryValue target = MonetaryValue.ZERO;
    public String description = null;
    public String fiscalYear = null;
    public String name = null;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FundingNodeRef that = (FundingNodeRef) o;
        return Objects.equals(fundingSourceRefs, that.fundingSourceRefs) && Objects.equals(target, that.target) && Objects.equals(description, that.description) && Objects.equals(fiscalYear, that.fiscalYear) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fundingSourceRefs, target, description, fiscalYear, name);
    }
}
