package logicole.gateway.services.realpropertyproject.formbuilder;

import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementForm;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public abstract class RequirementFormBuilder<T extends RequirementForm> {

    enum FacilityFormat {
        NUMBER_AND_NAME,
        NUMBER
    }

    void validateRequirement(Requirement requirement) {
        if (requirement == null) {
            throw new ApplicationException("A requirement is required.");
        }
    }

    void validateFacility(Requirement requirement, Facility facility) {
        if (facility == null && StringUtil.isEmptyOrNull(requirement.interimFacilityNumber)) {
            throw new ApplicationException("A Facility is required");
        }
    }

    void populateRequirementDetails(T form, Requirement requirement) {
        form.id = requirement.getId();
        form.requirementNumber = requirement.requirementNumber;
        form.title = requirement.title;
        form.description = requirement.description;

        if (requirement.requestDate != null) {
            form.requestDate = formatDate(requirement.requestDate);
            form.requestTime = formatTime(requirement.requestDate);
        }

        if (requirement.typeRef != null) {
            form.classification = requirement.typeRef.description;
        }

        if (requirement.priority != null) {
            form.priorityCode = requirement.priority.code;
        }

        if (requirement.workflowState != null && requirement.workflowState.currentStep != null) {
            form.status = requirement.workflowState.currentStep.name;
        }
    }

    void populateRequesterInformation(T form, Requirement requirement) {
        form.requesterName = requirement.requesterName;
        form.requesterPhone = requirement.requesterPhoneNumber;

        if (requirement.managedByNodeRef != null) {
            form.organization = requirement.managedByNodeRef.name;
        }
    }

    void populateLocation(T form, Requirement requirement) {
        form.otherLocation = requirement.otherLocation;

        if (requirement.siteRef != null) {
            form.site = requirement.siteRef.name;
        }

        if (requirement.managedByNodeRef != null) {
            form.installation = requirement.managedByNodeRef.name;
        }

        form.facilities = new ArrayList<>();
        form.facilities.addAll(populateFacility(requirement, FacilityFormat.NUMBER_AND_NAME));
    }

    List<String> populateFacility(Requirement requirement, FacilityFormat facilityFormat) {
        List<String> facilityInfo = new ArrayList<>();
        if (requirement.facilityRef != null && requirement.facilityRef.getId() != null) {
            if (facilityFormat.equals(FacilityFormat.NUMBER)) {
                facilityInfo.add(requirement.facilityRef.facilityNumber);
            } else if (facilityFormat.equals(FacilityFormat.NUMBER_AND_NAME)) {
                facilityInfo.add(formatFacility(requirement.facilityRef));
            }
        }
        if (Boolean.TRUE.equals(requirement.isPackageInd) && requirement.packageChildList != null && !requirement.packageChildList.isEmpty()) {
            facilityInfo.addAll(requirement.packageChildList.stream().map(child -> {
                if (facilityFormat.equals(FacilityFormat.NUMBER)) {
                    return child.facilityRef.facilityNumber;
                } else if (facilityFormat.equals(FacilityFormat.NUMBER_AND_NAME)) {
                    return formatFacility(child.facilityRef);
                } else {
                    return null;
                }
            }).collect(Collectors.toList()));
        }
        return facilityInfo;
    }

    String formatFacility(FacilityRef facilityRef) {
        return facilityRef.facilityNumber + " - " + facilityRef.name;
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

    void populateDescriptionAndJustification(RequirementForm form, Requirement requirement) {
        form.descriptionAndJustification = "";

        if (requirement.description != null) {
            form.descriptionAndJustification += requirement.description;
        }

        if (requirement.description != null && requirement.justification != null) {
            form.descriptionAndJustification += System.lineSeparator();
        }

        if (requirement.justification != null) {
            form.descriptionAndJustification += ("JUSTIFICATION: " + requirement.justification);
        }
    }

    void populateRemarks(RequirementForm form, Requirement requirement) {
        StringBuilder remarks = new StringBuilder();
        form.remarks = "";

        if (requirement.requirementNumber != null) {
            stringBuilderAppend(remarks, "", requirement.requirementNumber);
        }

        if (requirement.spaceRefList != null && !requirement.spaceRefList.isEmpty()) {
            StringBuilder spaces = new StringBuilder();
            for (SpaceRef spaceRef : requirement.spaceRefList) {
                stringBuilderAppend(spaces, ", ", spaceRef.identifier );
                stringBuilderAppend(spaces, " - ", spaceRef.localName);
            }
            stringBuilderAppend(remarks, " / ", spaces.toString());
        }

        if (requirement.zoneRefList != null && !requirement.zoneRefList.isEmpty()) {
            StringBuilder zones = new StringBuilder();
            for (ZoneRef zoneRef : requirement.zoneRefList) {
                stringBuilderAppend(zones, ", ", zoneRef.name);
                stringBuilderAppend(zones, " - ", zoneRef.zoneTypeRef.name);
            }
            stringBuilderAppend(remarks, " / ", zones.toString());
        }

        if (requirement.requesterEmail != null) {
            stringBuilderAppend(remarks, " / ", requirement.requesterEmail);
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
