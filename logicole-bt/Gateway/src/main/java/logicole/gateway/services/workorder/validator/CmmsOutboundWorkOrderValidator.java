package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CmmsOutboundWorkOrderValidator {

    public void validate(WorkOrder workOrder, Facility facility) {
        if (ListUtil.isEmpty(workOrder.assignments)) {
            throw new ValidationException("Work Order must have at least one assignment before being sent to External CMMS");
        }
        if (null == workOrder.cmmsExpenseCenterRef) {
            throw new ValidationException("Work Order must have an External CMMS Expense Center before being sent to External CMMS");
        }
        if (StringUtil.isEmptyOrNull(workOrder.managedByOrganizationRef.nodeIdentifier)) {
            throw new ValidationException("Work Order must be associated to a source before being sent to External CMMS");
        }
        if (StringUtil.isEmptyOrNull(facility.facilityRpuid)) {
            throw new ValidationException("Work Order must be associated to a facility with a RPUID before being sent to External CMMS");
        }
    }
}
