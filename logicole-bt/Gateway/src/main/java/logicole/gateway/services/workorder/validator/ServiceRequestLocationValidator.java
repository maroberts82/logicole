package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ServiceRequestLocationValidator {
    public void validate(WorkOrder serviceRequest) {
        if (serviceRequest == null) {
            throw new ValidationException("Work Order cannot be null");
        }

        if (serviceRequest.siteRef == null) {
            throw new ValidationException("Site cannot be null");
        }

        if (serviceRequest.facilityRef == null) {
            throw new ValidationException("Facility cannot be null");
        }

        if (serviceRequest.otherLocation == null && (serviceRequest.spaceRefs == null || serviceRequest.spaceRefs.isEmpty())) {
            throw new ValidationException("A room or other location is required.");
        }
    }
}
