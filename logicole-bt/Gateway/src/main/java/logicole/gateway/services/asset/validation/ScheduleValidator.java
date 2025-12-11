package logicole.gateway.services.asset.validation;

import com.google.common.base.Objects;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ScheduleValidator {

    public void validate(Schedule schedule, boolean assetRequired) {
        List<String> errors = new ArrayList<>();
        validateDetails(schedule, assetRequired, errors);
        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateDetails(Schedule schedule, boolean assetRequired, List<String> errors) {
        if (schedule == null) {
            throw new ValidationException("Schedule is required");
        }

        if (schedule.maintenanceProcedureRef == null || StringUtil.isEmptyOrNull(schedule.maintenanceProcedureRef.getId())) {
            errors.add("MaintenanceProcedureRef is required");
        }

        if (schedule.facilityRef == null || StringUtil.isEmptyOrNull(schedule.facilityRef.getId())) {
            errors.add("FacilityRef is required");
        }

        validateDates(schedule, errors);
        validateRecurrence(schedule, errors);
        validateBusinessContact(schedule, errors);
        validateLocationInfo(schedule, errors);

        if (assetRequired) {
            validateAssets(schedule, errors);
        }
    }

    private void validateDates(Schedule schedule, List<String> errors) {
        if (schedule.startDate == null) {
            errors.add("Start Date cannot be null");
        } else if (schedule.endDate != null && !DateUtil.isDateOrderCorrect(schedule.startDate, schedule.endDate)) {
            errors.add("End Date cannot be prior to Start Date");
        }
    }

    private void validateRecurrence(Schedule schedule, List<String> errors) {
        if (schedule.recurrence == null || schedule.recurrence.recurrenceType == null) {
            errors.add("Recurrence is required");
        } else if (ERecurrenceType.WEEKLY.equals(schedule.recurrence.recurrenceType) && ListUtil.isEmpty(schedule.recurrence.selectedDaysOfWeek)) {
            errors.add("For weekly recurrence, selected day of the week is required");
        } else if (ERecurrenceType.DAILY.equals(schedule.recurrence.recurrenceType) && ListUtil.isEmpty(schedule.recurrence.selectedDaysOfWeek)) {
            errors.add("For daily recurrence, selected day(s) of the week are required");
        }
    }

    private void validateBusinessContact(Schedule schedule, List<String> errors) {
        if (schedule.scheduleBusinessContact == null ||
                schedule.scheduleBusinessContact.businessContactRef == null ||
                schedule.scheduleBusinessContact.businessContactRef.getId() == null) {
            errors.add("ScheduleBusinessContact is required");
        }
    }

    private void validateAssets(Schedule schedule, List<String> errors) {
        if (ListUtil.isEmpty(schedule.assetRefs) ||
                StringUtil.isEmptyOrNull(schedule.assetRefs.get(0).getId()) ||
                StringUtil.isEmptyOrNull(schedule.assetRefs.get(0).identifier)) {
            errors.add("At least one valid AssetRef is required");
        } else if (!assetRefsMatchFacilityRef(schedule)) {
            errors.add("FacilityRef must match AssetRef.FacilityRef");
        }
    }

    private boolean assetRefsMatchFacilityRef(Schedule schedule) {
        boolean retVal = true;

        if (schedule.facilityRef == null || StringUtil.isEmptyOrNull(schedule.facilityRef.getId())) {
            retVal = false;
        } else if (!ListUtil.isEmpty(schedule.assetRefs)) {
            for (AssetRef assetRef : schedule.assetRefs) {
                if (assetRef.facilityRef == null || StringUtil.isEmptyOrNull(assetRef.facilityRef.getId())) {
                    retVal = false;
                    break;
                }
                if (!assetRef.facilityRef.getId().equals(schedule.facilityRef.getId())) {
                    retVal = false;
                    break;
                }
            }
        }
        return retVal;
    }

    private void validateLocationInfo(Schedule schedule, List<String> errors) {
        if (ListUtil.isEmpty(schedule.spaceRefs) && StringUtil.isBlankOrNull(schedule.otherLocation)) {
            errors.add("Room and other Location cannot both be empty");
        }
        if (!ListUtil.isEmpty(schedule.spaceRefs)) {
            long roomCount = schedule.spaceRefs.stream().map(SpaceRef::getId).distinct().count();
            if (roomCount != schedule.spaceRefs.size()) {
                errors.add("Rooms cannot contain duplicates");
            }
        }
    }

    public void validateNoDuplicates(Schedule schedule, List<Schedule> schedulesByAssets) {
        if (!ListUtil.isEmpty(schedulesByAssets)) {
            List<String> matchingScheduleIdentifiers = schedulesByAssets.stream()
                    .filter(scheduleByAsset -> !Objects.equal(scheduleByAsset.getId(), schedule.getId()))
                    .filter(scheduleByAsset -> Objects.equal(scheduleByAsset.maintenanceProcedureRef.id, schedule.maintenanceProcedureRef.id))
                    .map(scheduleByAsset -> scheduleByAsset.scheduleIdentifier)
                    .collect(Collectors.toList());

            if (!ListUtil.isEmpty(matchingScheduleIdentifiers)) {
                String scheduleIdentifiersString = StringUtil.convertListToCsv(matchingScheduleIdentifiers);

                List<String> assetIdentifiers = new ArrayList<>();
                for (AssetRef assetRef : schedule.assetRefs) {
                    assetIdentifiers.add(assetRef.identifier);
                }
                String assetIdentifiersString = StringUtil.convertListToCsv(assetIdentifiers);

                throw new ValidationException(
                        String.format(
                                "A Schedule already exists containing selected (or associated) Equipment for Maintenance" +
                                        "Procedure %s. (Equipment Asset(s) include: %s; Schedule(s) include: %s).",
                                schedule.maintenanceProcedureRef.procedureIdentifier,
                                assetIdentifiersString,
                                scheduleIdentifiersString));
            }
        }
    }
}
