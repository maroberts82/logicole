package logicole.common.datamodels.realproperty.lookupdata.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class ReimbursableAgreementSupportRef extends ReferenceObject {
    public String code;
    public String description;
    public Integer supportPercentage;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ReimbursableAgreementSupportRef that = (ReimbursableAgreementSupportRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description) && Objects.equals(supportPercentage, that.supportPercentage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description, supportPercentage);
    }
}

