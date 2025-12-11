package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;

public abstract class WorkOrderFormBuilder<T extends WorkOrderForm> {

    void validate(WorkOrder workOrder) {
        if (workOrder == null) {
            throw new ApplicationException("A work order is required.");
        }
    }

    void populateWorkOrderDetails(T form, WorkOrder workOrder) {
        form.workOrderNumber = workOrder.workOrderNumber;
        form.subject = workOrder.subject;
        form.description = workOrder.description;

        if (workOrder.requestDate != null) {
            form.requestDate = formatDate(workOrder.requestDate);
            form.requestTime = formatTime(workOrder.requestDate);
        }

        if (workOrder.classificationTypeRef != null) {
            form.classification = workOrder.classificationTypeRef.name;
        }

        if (workOrder.priorityGroupRef != null) {
            form.priorityGroup = workOrder.priorityGroupRef.name;
        }

        if (workOrder.workflowState != null && workOrder.workflowState.currentStep != null) {
            form.status = workOrder.workflowState.currentStep.name;
        }
    }

    void populateRequesterInformation(T form, WorkOrder workOrder) {
        form.requesterName = workOrder.requesterName;
        form.requesterPhone = workOrder.requesterContactNumber;

        if (workOrder.managedByOrganizationRef != null) {
            form.organization = workOrder.managedByOrganizationRef.name;
        }
    }

    void populateLocation(T form, WorkOrder workOrder) {
        form.otherLocation = workOrder.otherLocation;

        if (workOrder.siteRef != null) {
            form.site = workOrder.siteRef.name;
        }

        if (workOrder.managedByOrganizationRef != null) {
            form.installation = workOrder.managedByOrganizationRef.name;
        }

        if (workOrder.facilityRef != null) {
            form.facility = workOrder.facilityRef.facilityNumber + " - " + workOrder.facilityRef.name;
        }
    }

    String formatDate(Date date) {
        DateTimeFormatter datePattern = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return date != null ? DateUtil.localDateFromDate(date).format(datePattern) : "";
    }

    String formatTime(Date date) {
        String formattedTime = "";
        DateTimeFormatter timePattern = DateTimeFormatter.ofPattern("HH:mm:ss");

        if (date != null) {
            LocalDateTime localDateTime = DateUtil.localDateTimeFromDate(date);
            formattedTime = localDateTime.toLocalTime().format(timePattern);
        }


        return formattedTime;
    }

    void populateAssignments(T form, WorkOrder workOrder) {
        ArrayList<ReportAssignment> reportAssignments = new ArrayList<>();
        ReportAssignment currentAssignment = new ReportAssignment();

        if (workOrder.assignments != null) {
            for (Assignment assignment : workOrder.assignments) {
                reportAssignments.add(createReportAssignment(assignment));
            }
        }

        form.assignments = reportAssignments;
    }

    ReportAssignment createReportAssignment(Assignment assignment) {
        ReportAssignment reportAssignment = new ReportAssignment();
        if (assignment.skillRef != null && assignment.skillRef.name != null) {
            reportAssignment.shop = assignment.skillRef.name;
        }
        if (assignment.businessContactRef != null && assignment.businessContactRef.name != null) {
            reportAssignment.businessContact = assignment.businessContactRef.name;
        }
        reportAssignment.personnel = formatPersonnel(assignment.personnel);
        if (assignment.reason != null && assignment.reason.displayText != null) {
            reportAssignment.reason = assignment.reason.displayText;
        }
        reportAssignment.assignedDate = formatDate(assignment.assignedDate);
        reportAssignment.requiredCompletionDate = formatDate(assignment.requiredCompletionDate);
        return reportAssignment;
    }

    String formatPersonnel(Personnel personnel) {
        StringBuilder personnelString = new StringBuilder(100);

        if (personnel != null && personnel.contact != null) {
            if (personnel.contact.firstName != null) {
                personnelString.append(personnel.contact.firstName);
            }

            if (personnel.contact.firstName != null && personnel.contact.lastName != null) {
                personnelString.append(" ");
            }

            if (personnel.contact.lastName != null) {
                personnelString.append(personnel.contact.lastName);
            }
        }

        return personnelString.toString();
    }

    void populateActions(T form, WorkOrder workOrder) {
        ArrayList<ReportAction> reportActions = new ArrayList<>();
        if (workOrder.workflowState != null && workOrder.workflowState.workflowStepHistories != null
                && !workOrder.workflowState.workflowStepHistories.isEmpty()) {
            for (WorkflowStep workflowStep : workOrder.workflowState.workflowStepHistories) {
                reportActions.add(createAction(workflowStep));
            }
        }

        form.actions = reportActions;
    }

    ReportAction createAction(WorkflowStep workflowStep) {
        ReportAction reportAction = new ReportAction();

        if (workflowStep.name != null) {
            reportAction.step = workflowStep.name;
        }

        if (workflowStep.workflowActionName != null) {
            reportAction.action = workflowStep.workflowActionName;
        }

        if (workflowStep.message != null) {
            reportAction.message = workflowStep.message;
        }

        if (workflowStep.stepEntryDate != null) {
            reportAction.entryDate = formatDate(workflowStep.stepEntryDate);
        }

        if (workflowStep.actionDate != null) {
            reportAction.actionDate = formatDate(workflowStep.actionDate);
        }

        if (workflowStep.currentUserBtRef != null) {
            reportAction.actionBy = workflowStep.currentUserBtRef.fullName;
        }

        if (workflowStep.workflowStepDuration != null) {
            reportAction.numberOfDays = String.valueOf(workflowStep.workflowStepDuration.calendarDays);
        }

        return reportAction;
    }

    void populateParts(T form, WorkOrder workOrder) {
        ArrayList<ReportPart> reportParts = new ArrayList<>();
        if (workOrder.nonCatalogParts != null && !workOrder.nonCatalogParts.isEmpty()) {
            for (NonCatalogPart part : workOrder.nonCatalogParts) {
                reportParts.add(createPart(part));
            }
        }

        form.parts = reportParts;
    }

    ReportPart createPart(NonCatalogPart part) {
        ReportPart reportPart = new ReportPart();

        if (part.partDescription != null) {
            reportPart.description = part.partDescription;
        }

        if (part.partNumber != null) {
            reportPart.number = part.partNumber;
        }

        if (part.providedBy != null) {
            reportPart.providedBy = part.providedBy.toString();
        }

        if (part.source != null) {
            reportPart.source = part.source;
        }

        if (part.quantityUsed != null) {
            reportPart.quantityUsed = part.quantityUsed.toString();
        }

        if (part.unitCost != null) {
            reportPart.unitCost = part.unitCost.getUSCurrencyFormat();
        }

        if (part.unitCost != null && part.quantityUsed != null) {
            reportPart.totalCost = part.unitCost.multiply(part.quantityUsed).getUSCurrencyFormat();
        }

        if (part.partDescription != null) {
            reportPart.description = part.partDescription;
        }

        return reportPart;
    }

    void populateDescriptionAndJustification(WorkOrderForm form, WorkOrder workOrder) {
        form.descriptionAndJustification = "";

        if (workOrder.description != null) {
            form.descriptionAndJustification += workOrder.description;
        }

        if (workOrder.description != null && workOrder.justification != null) {
            form.descriptionAndJustification += System.lineSeparator();
        }

        if (workOrder.justification != null) {
            form.descriptionAndJustification += ("JUSTIFICATION: " + workOrder.justification);
        }
    }

    void populateRemarks(WorkOrderForm form, WorkOrder workOrder) {
        StringBuilder remarks = new StringBuilder();
        form.remarks = "";

        if (workOrder.workOrderNumber != null) {
            stringBuilderAppend(remarks, "", workOrder.workOrderNumber);
        }

        if (workOrder.spaceRefs != null && !workOrder.spaceRefs.isEmpty()) {
            StringBuilder spaces = new StringBuilder();
            for (SpaceRef spaceRef : workOrder.spaceRefs) {
                stringBuilderAppend(spaces, ", ", spaceRef.identifier );
                stringBuilderAppend(spaces, " - ", spaceRef.localName);
            }
            stringBuilderAppend(remarks, " / ", spaces.toString());
        }

        if (workOrder.otherLocation != null) {
            stringBuilderAppend(remarks, " / ", workOrder.otherLocation);
        }

        if (workOrder.zoneRefs != null && !workOrder.zoneRefs.isEmpty()) {
            StringBuilder zones = new StringBuilder();
            for (ZoneRef zoneRef : workOrder.zoneRefs) {
                stringBuilderAppend(zones, ", ", zoneRef.name);
                stringBuilderAppend(zones, " - ", zoneRef.zoneTypeRef.name);
            }
            stringBuilderAppend(remarks, " / ", zones.toString());
        }

        if (remarks.length() > 0) {
            form.remarks = remarks.toString();
        }
    }

    void stringBuilderAppend(StringBuilder stringBuilder, String preAppendDelimiter, String stringToAppend) {
        if (stringToAppend != null && stringToAppend.length() > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(preAppendDelimiter);
            }
            stringBuilder.append(stringToAppend);
        }
    }
}
