package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.workorder.AssociateWorkOrder;
import logicole.common.datamodels.workorder.ReportEquipment;
import logicole.common.datamodels.workorder.ReportRoom;
import logicole.common.datamodels.workorder.UnscheduledWorkRequestForm;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UnscheduledWorkRequestFormBuilder extends WorkOrderFormBuilder<UnscheduledWorkRequestForm> {

    public UnscheduledWorkRequestForm buildReport(WorkOrder workOrder, List<Asset> assets, List<RoomSummary> rooms, boolean isWithActions, boolean isWithEquipment) {
        validate(workOrder);
        UnscheduledWorkRequestForm form = new UnscheduledWorkRequestForm();
        form.formTitle = "UNSCHEDULED WORK ORDER FORM";
        populateWorkOrderDetails(form, workOrder);
        populateEstimatedDates(form, workOrder);
        populateRequesterInformation(form, workOrder);
        populateLocation(form, workOrder);
        populateAssignments(form, workOrder);
        populateParts(form, workOrder);
        populateRooms(form, rooms);
        populateUnscheduledWorkOrders(form, workOrder.associateWorkOrders);

        if (isWithEquipment) {
            populateEquipment(form, assets);
        }

        if (isWithActions) {
            populateActions(form, workOrder);
        }

        return form;
    }

    private void populateEquipment(UnscheduledWorkRequestForm form, List<Asset> assets) {
        ArrayList<ReportEquipment> reportEquipment = new ArrayList<>();
        if (assets != null && !assets.isEmpty()) {
            for (Asset asset : assets) {
                reportEquipment.add(createReportEquipment(asset));
            }
        }

        form.equipment = reportEquipment;
    }

    private ReportEquipment createReportEquipment(Asset asset) {
        ReportEquipment reportEquipment = new ReportEquipment();

        if (asset.identifier != null) {
            reportEquipment.identifier = asset.identifier;
        }

        if (asset.facilitySystemRef != null) {
            reportEquipment.facilitySystem = asset.facilitySystemRef.description;
        }

        if (asset.nomenclatureRef != null) {
            reportEquipment.nomenclature = asset.nomenclatureRef.nomenclatureText;
        }

        if (asset.assetGroupRef != null) {
            reportEquipment.groupName = asset.assetGroupRef.assetGroupName;
        }

        if (asset.locationInformation != null && asset.locationInformation.otherLocation != null) {
            reportEquipment.otherLocation = asset.locationInformation.otherLocation;
        }

        if (asset.assetProduct != null && asset.assetProduct.riskFactor != null) {
            reportEquipment.riskFactor = asset.assetProduct.riskFactor.displayText;
        }

        if (asset.locationInformation != null && asset.locationInformation.spaceRef != null) {
            reportEquipment.roomNumber = asset.locationInformation.spaceRef.identifier;
        }

        return reportEquipment;
    }

    private void populateRooms(UnscheduledWorkRequestForm report, List<RoomSummary> rooms) {
        List<ReportRoom> reportRooms = new ArrayList<>();

        if (rooms != null && !rooms.isEmpty()) {
            for (RoomSummary room : rooms) {
                reportRooms.add(createReportRoom(room));
            }
        }

        report.rooms = reportRooms;
    }

    private void populateUnscheduledWorkOrders(UnscheduledWorkRequestForm report, List<AssociateWorkOrder> associateWorkOrders) {
        if (associateWorkOrders != null && !associateWorkOrders.isEmpty()) {
            StringBuilder unscheduledWorkOrders = new StringBuilder(100);

            for (AssociateWorkOrder associateWorkOrder : associateWorkOrders) {
                unscheduledWorkOrders.append(associateWorkOrder.workOrderNumber);
                unscheduledWorkOrders.append(", ");
            }

            report.unscheduledWorkOrders = unscheduledWorkOrders.toString();
            report.unscheduledWorkOrders = report.unscheduledWorkOrders.substring(0, report.unscheduledWorkOrders.length() - 2);
        }
    }

    private ReportRoom createReportRoom(RoomSummary room) {
        ReportRoom reportRoom = new ReportRoom();

        if (room.roomNumber != null) {
            reportRoom.roomNumber = room.roomNumber;
        }

        if (room.roomName != null) {
            reportRoom.roomName = room.roomName;
        }

        if (room.floorNumber != null) {
            reportRoom.floorNumber = room.floorNumber;
        }

        if (room.localRoomNumber != null) {
            reportRoom.localNumber = room.localRoomNumber;
        }

        StringBuilder departmentService = new StringBuilder(100);

        if (room.primaryDepartmentIdentifier != null && room.primaryOrganizationName != null) {
            departmentService.append(room.primaryDepartmentIdentifier);
            departmentService.append(" - ");
            departmentService.append(room.primaryDepartmentName);
            departmentService.append(" / ");
        }

        if (room.primaryOrganizationName != null && room.primaryDepartmentIdentifier != null) {
            departmentService.append(room.primaryOrganizationIdentifier);
            departmentService.append(" - ");
            departmentService.append(room.primaryOrganizationName);
        }

        reportRoom.departmentService = departmentService.toString();
        return reportRoom;
    }

    private void populateEstimatedDates(UnscheduledWorkRequestForm report, WorkOrder workOrder) {
        if (workOrder.estimatedStartDate != null) {
            report.estimatedStartDate = formatDate(workOrder.estimatedStartDate);
        }
        if (workOrder.estimatedCompletionDate != null) {
            report.estimatedCompletionDate = formatDate(workOrder.estimatedCompletionDate);
        }
    }
}
