package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.management.METransferRequest;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.gateway.services.asset.MedicalEquipmentService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class MedicalEquipmentTransferValidator {

    @Inject
    MedicalEquipmentService medicalEquipmentService;

    private List<String> errors = new ArrayList<>();

    public METransferRequest validate(METransferRequest meTransferRequest) {
        this.errors.clear();
        if (meTransferRequest.ids == null || meTransferRequest.ids.isEmpty()) {
            this.errors.add("Medical Equipment IDs are required");
        }
        meTransferRequest.customerRef = validateCustomerRef(meTransferRequest.customerRef);
        meTransferRequest.organizationRef = validateOrganizationRef(meTransferRequest.organizationRef);
        if (!this.errors.isEmpty()) {
            String message = String.join("; ", this.errors);
            throw new ValidationException(message);
        }
        return meTransferRequest;
    }

    private OrganizationRef validateCustomerRef(OrganizationRef customerRef) {
        if (customerRef == null || customerRef.id == null) {
            this.errors.add("Customer is required");
        } else {
            Organization customer = medicalEquipmentService.getOrganizationById(customerRef.id);
            if (customer == null) {
                this.errors.add("Invalid Customer");
            } else {
                return customer.getRef();
            }
        }
        return null;
    }

    private OrganizationRef validateOrganizationRef(OrganizationRef organizationRef) {
        if (organizationRef == null || organizationRef.id == null) {
            this.errors.add("Organization is required");
        } else {
            Organization organization = medicalEquipmentService.getOrganizationById(organizationRef.id);
            if (organization == null) {
                this.errors.add("Invalid Organization");
            } else {
                return organization.getRef();
            }
        }
        return null;
    }

}
