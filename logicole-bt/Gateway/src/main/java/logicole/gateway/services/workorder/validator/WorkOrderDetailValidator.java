package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.Date;

@ApplicationScoped
public class WorkOrderDetailValidator {

    protected static final int DAYS_PAST = 60;

    public void validate(WorkOrder workOrder) {
        if (workOrder.requestDate == null) {
            throw new ApplicationException("Request Date is required");
        }
        LocalDate minLocalDate = LocalDate.now().minusDays(DAYS_PAST);
        Date minDate = DateUtil.dateFromLocalDate(minLocalDate);
        if (workOrder.requestDate.before(minDate) && workOrder.dmlssWorkRequestSerial == null) {
            throw new ApplicationException(String.format("Request Date cannot be before %s", minLocalDate));
        }
        if (workOrder.requestDate.after(new Date())) {
            throw new ApplicationException("Request Date cannot be after today");
        }
        if (workOrder.priorityGroupRef == null) {
            throw new ApplicationException("Priority Group is required");
        }
        if (StringUtil.isEmptyOrNull(workOrder.requesterName)) {
            throw new ApplicationException("Requester Name is required");
        }
        if (StringUtil.isEmptyOrNull(workOrder.requesterContactNumber)) {
            throw new ApplicationException("Requester Contact Number is required");
        }
        if (StringUtil.isEmptyOrNull(workOrder.subject)) {
            throw new ApplicationException("Subject is required");
        }
        if (workOrder.classificationTypeRef == null) {
            throw new ApplicationException("Classification Type is required");
        }
        if (StringUtil.isEmptyOrNull(workOrder.description)) {
            throw new ApplicationException("Description is required");
        }
    }

}
