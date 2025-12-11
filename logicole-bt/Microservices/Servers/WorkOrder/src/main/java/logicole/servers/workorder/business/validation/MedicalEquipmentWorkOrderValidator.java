package logicole.servers.workorder.business.validation;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;
import java.util.Date;

@ApplicationScoped
public class MedicalEquipmentWorkOrderValidator {
    public void validate(WorkOrder workOrder) {
        validateRequiredFieldIsPopulated("Work Order", workOrder);
        validateRequiredFieldIsPopulated("Priority Group", workOrder.priorityGroupRef);
        validateRequiredFieldIsPopulated("Request Date", workOrder.requestDate);
        validateRequiredFieldIsPopulated("Service Requested", workOrder.serviceRequested);
        validateRequiredFieldIsPopulated("Work Location", workOrder.workLocation);
        validateRequiredFieldIsPopulated("Work Order Type", workOrder.workOrderTypeRef);
        validateRequiredFieldIsPopulated("Category", workOrder.classificationTypeRef);
        validateCustomerOrEquipmentIsPopulated(workOrder);
        validateRequestDateIsValid(workOrder);
    }

    private <T> void validateRequiredFieldIsPopulated(String name, T value) {
        if (value == null) {
            throw new ValidationException(String.format("%s is required", name));
        }
    }

    private void validateCustomerOrEquipmentIsPopulated(WorkOrder workOrder) {
        if (!isValidRef(workOrder.assetRef)
                && !isValidRef(workOrder.medicalEquipmentWrapper.customerRef)) {
            throw new ValidationException("Equipment or Customer is required");
        }
    }

    private boolean isValidRef(ReferenceObject ref) {
        return ref != null && ref.id != null;
    }

    private void validateRequestDateIsValid(WorkOrder workOrder) {
        Date today = new Date();

        if (workOrder.requestDate.after(today)) {
            throw new ValidationException("Request Date cannot be in the future");
        }
    }
}
