package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.Navfac9WorkRequestForm;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class Navfac9WorkRequestFormBuilder extends WorkOrderFormBuilder<Navfac9WorkRequestForm> {

    public Navfac9WorkRequestForm buildReport(WorkOrder workOrder, List<Space> rooms) {
        validate(workOrder);
        Navfac9WorkRequestForm report = new Navfac9WorkRequestForm();
        populateWorkOrderDetails(report, workOrder);
        populateRequesterInformation(report, workOrder);
        populateLocation(report, workOrder, rooms);
        populateEstimatedStartDate(report, workOrder);
        return report;
    }

    @Override
    protected void populateWorkOrderDetails(Navfac9WorkRequestForm report, WorkOrder workOrder) {
        super.populateWorkOrderDetails(report, workOrder);
        report.formTitle = "NAVFAC9-11014/20";
        this.populateDescriptionAndJustification(report, workOrder);
    }

    private void populateLocation(Navfac9WorkRequestForm report, WorkOrder workOrder, List<Space> rooms) {
        super.populateLocation(report, workOrder);

        if (rooms != null && !rooms.isEmpty()) {
            StringBuilder roomNumbers = new StringBuilder(100);

            for (Space space : rooms) {
                roomNumbers.append(space.identifier);
                roomNumbers.append(", ");
            }

            report.roomNumbers = roomNumbers.toString();
            report.roomNumbers = report.roomNumbers.substring(0, report.roomNumbers.length() - 2);
        }
    }

    private void populateEstimatedStartDate(Navfac9WorkRequestForm report, WorkOrder workOrder) {
        if (workOrder.assignments != null && !workOrder.assignments.isEmpty()) {
            Assignment currentAssignment = workOrder.assignments.get(workOrder.assignments.size() - 1);

            if (currentAssignment.assignedDate != null) {
                report.estimatedStartDate = formatDate(currentAssignment.assignedDate);
            }
        }
    }
}
