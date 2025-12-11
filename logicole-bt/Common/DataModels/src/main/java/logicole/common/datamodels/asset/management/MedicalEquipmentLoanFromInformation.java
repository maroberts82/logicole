package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.organization.OrganizationRef;

import java.util.Objects;

public class MedicalEquipmentLoanFromInformation {
    public String pocFirstName;
    public String pocLastName;

    public OrganizationRef loanFromOrganizationRef;
    public OrganizationRef loanFromCustomerRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MedicalEquipmentLoanFromInformation that = (MedicalEquipmentLoanFromInformation) o;
        return Objects.equals(pocFirstName, that.pocFirstName) && Objects.equals(pocLastName, that.pocLastName) && Objects.equals(loanFromOrganizationRef, that.loanFromOrganizationRef) && Objects.equals(loanFromCustomerRef, that.loanFromCustomerRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pocFirstName, pocLastName, loanFromOrganizationRef, loanFromCustomerRef);
    }
}
