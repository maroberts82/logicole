package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.lookupdata.CleaningRequirementRef;
import logicole.common.datamodels.workorder.CostumerComplaintRecordForm;
import logicole.common.datamodels.workorder.ReportCleaningRequirement;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CustomerComplaintRecordFormBuilder extends WorkOrderFormBuilder<CostumerComplaintRecordForm> {

    public CostumerComplaintRecordForm buildReport(WorkOrder workOrder, List<Space> rooms) {
        validate(workOrder);
        CostumerComplaintRecordForm report = new CostumerComplaintRecordForm();
        report.formTitle = "CUSTOMER COMPLAINT RECORD";
        populateWorkOrderDetails(report, workOrder);
        populateRequesterInformation(report, workOrder);
        populateLocation(report, workOrder);
        populateRoomAndCleaningRequirements(report, rooms);
        return report;
    }

    private void populateRoomAndCleaningRequirements(CostumerComplaintRecordForm report, List<Space> rooms) {
        Map<String, List<String>> cleaningRequirementRooms = new HashMap<>();
        List<ReportCleaningRequirement> cleaningRequirements = new ArrayList<>();
        StringBuilder roomNumbers = new StringBuilder();

        if (rooms != null && !rooms.isEmpty()) {
            for (Space room : rooms) {
                roomNumbers.append(room.identifier);
                roomNumbers.append(", ");
                CleaningRequirementRef cleaningRequirement = null;

                if (room.cleaningReq != null && room.cleaningReq.cleaningReqmtRef != null) {
                    cleaningRequirement = room.cleaningReq.cleaningReqmtRef;
                }

                if (cleaningRequirement != null) {
                    List<String> roomsWithRequirement = cleaningRequirementRooms.get(cleaningRequirement.code);

                    if (roomsWithRequirement == null) {
                        roomsWithRequirement = new ArrayList<>();
                        cleaningRequirementRooms.put(cleaningRequirement.code, roomsWithRequirement);
                        cleaningRequirements.add(createReportCleaningRequirement(cleaningRequirement, roomsWithRequirement));
                    }

                    roomsWithRequirement.add(room.identifier);
                }
            }

            report.roomNumbers = roomNumbers.toString();
            report.roomNumbers = report.roomNumbers.substring(0, report.roomNumbers.length() - 2);
        }

        report.cleaningRequirements = cleaningRequirements;
    }

    private ReportCleaningRequirement createReportCleaningRequirement(CleaningRequirementRef cleaningRequirement, List<String> roomsWithRequirement) {
        ReportCleaningRequirement reportCleaningRequirement = new ReportCleaningRequirement();
        reportCleaningRequirement.number = cleaningRequirement.code;
        reportCleaningRequirement.text = cleaningRequirement.description;
        reportCleaningRequirement.rooms = roomsWithRequirement;
        return reportCleaningRequirement;
    }
}
