package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.ref.ReferenceObject;
import java.util.Objects;

public class MedicalEquipmentAssetLoanRef extends ReferenceObject {
    public Boolean isActive;
    public String loanIdentifier;
    public MedicalEquipmentLoanFromInformation loanFromInformation;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MedicalEquipmentAssetLoanRef that = (MedicalEquipmentAssetLoanRef) o;
        return Objects.equals(isActive, that.isActive) && Objects.equals(loanIdentifier, that.loanIdentifier) && Objects.equals(loanFromInformation, that.loanFromInformation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isActive, loanIdentifier, loanFromInformation);
    }
}
