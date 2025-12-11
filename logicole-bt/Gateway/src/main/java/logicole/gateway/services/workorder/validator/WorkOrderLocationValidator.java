package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WorkOrderLocationValidator {

    private static final String LOCATION_VALIDATION_MESSAGE_TEMPLATE = "Cannot update location: %s";

    public void validate(WorkOrder workOrder) {
        if (workOrder == null) {
            throw new ValidationException("Work Order cannot be null");
        }

        if (workOrder.siteRef == null) {
            throw new ValidationException("Site cannot be null");
        }

        if (workOrder.facilityRef == null) {
            throw new ValidationException("Facility cannot be null");
        }
    }

    public void validateUpdate(WorkOrder workOrder) {
        validate(workOrder);

        if (workOrder.assetRefs != null && !workOrder.assetRefs.isEmpty()) {
            throw new ValidationException(String.format(LOCATION_VALIDATION_MESSAGE_TEMPLATE, "Equipment assigned"));
        }

        if (workOrder.sectionRefs != null && !workOrder.sectionRefs.isEmpty()) {
            throw new ValidationException(String.format(LOCATION_VALIDATION_MESSAGE_TEMPLATE, "Sections assigned"));
        }

        if (workOrder.spaceRefs != null && !workOrder.spaceRefs.isEmpty()) {
            throw new ValidationException(String.format(LOCATION_VALIDATION_MESSAGE_TEMPLATE, "Rooms assigned"));
        }

        if (workOrder.assignments != null && !workOrder.assignments.isEmpty()) {
            throw new ValidationException(String.format(LOCATION_VALIDATION_MESSAGE_TEMPLATE, "Shop assigned"));
        }

        if (workOrder.isQualityAssuranceRequired) {
            throw new ValidationException(String.format(LOCATION_VALIDATION_MESSAGE_TEMPLATE, "Quality Assurance marked as required"));
        }

        if (workOrder.isQualityControlRequired) {
            throw new ValidationException(String.format(LOCATION_VALIDATION_MESSAGE_TEMPLATE, "Quality Control marked as required"));
        }
    }



}
