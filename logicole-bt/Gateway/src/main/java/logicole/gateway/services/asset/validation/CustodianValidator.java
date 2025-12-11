package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.ECustodianType;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.CustodianService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CustodianValidator {

    @Inject
    CustodianService service;

    public void validate(@NotNull Custodian custodian, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateDetails(custodian, errors);
        validateCanEdit(currentOrgId, custodian, errors);
        validateUnique(currentOrgId, custodian, errors);
        validateDates(custodian, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateSubcustodian(@NotNull Custodian custodian, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateDetails(custodian, errors);
        validateCanEdit(currentOrgId, custodian, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateCanEdit(@NotNull Custodian custodian, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateCanEdit(currentOrgId, custodian, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateDetails(Custodian custodian, List<String> errors) {
        if (custodian.custodianType.equals(ECustodianType.CUSTODIAN)
                && (custodian.profileRef == null
                || StringUtil.isEmptyOrNull(custodian.profileRef.id)
                || StringUtil.isEmptyOrNull(custodian.profileRef.fullName))) {
            errors.add("Custodian Name is required");
        }

        if (custodian.custodianType.equals(ECustodianType.SUBCUSTODIAN)
                && (StringUtil.isEmptyOrNull(custodian.firstName)
                || StringUtil.isEmptyOrNull(custodian.lastName))) {
            errors.add("Subcustodian First Name and Last Name are required");
        }

        if (custodian.customerRef == null
                || StringUtil.isEmptyOrNull(custodian.customerRef.id)
                || StringUtil.isEmptyOrNull(custodian.customerRef.name)) {
            errors.add("Customer is required");
        }

        if (custodian.title == null) {
            errors.add("Title is required");
        }

        if (custodian.phoneNumber == null) {
            errors.add("Phone Number is required");
        }

        if (custodian.email == null) {
            errors.add("Email is required");
        }
    }

    private void validateUnique(String currentOrgId, Custodian custodian, List<String> errors) {
        Custodian existingCustodian = service.getCustodianByOrgAndCustomer(custodian.customerRef.getId(), currentOrgId, ECustodianType.CUSTODIAN);
        if (existingCustodian != null && !existingCustodian.getId().equals(custodian.getId())) {
            errors.add("Customer already has Custodian");
        }
    }

    private void validateCanEdit(String currentOrgId, Custodian custodian, List<String> errors) {
        if (!currentOrgId.equals(custodian.managedByNodeRef.getId())) {
            errors.add("No permission for this operation");
        }
    }

    private void validateDates(Custodian custodian, List<String> errors) {
        if (custodian.departureDate != null) {
            if (custodian.startDate != null && custodian.startDate.after(custodian.departureDate)) {
                errors.add("Start Date must be before Departure Date");
            }

            if (custodian.orientationDate != null && custodian.orientationDate.after(custodian.departureDate)) {
                errors.add("Orientation Date must be before Departure Date");
            }
        }

        if (custodian.nextInventoryDate != null && custodian.lastInventoryDate != null && custodian.nextInventoryDate.before(custodian.lastInventoryDate)) {
            errors.add("Next Inventory Date must be after Last Inventory Date");
        }
    }

}
