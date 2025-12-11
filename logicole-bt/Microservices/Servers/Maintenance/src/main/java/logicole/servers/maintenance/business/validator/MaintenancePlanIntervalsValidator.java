package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class MaintenancePlanIntervalsValidator {

    public void validate(MaintenancePlan maintenancePlan) {
        if (maintenancePlan == null) {
            throw new ValidationException("Maintenance Plan is required");
        }

        if (maintenancePlan.maintenanceIntervals == null || maintenancePlan.maintenanceIntervals.isEmpty()) {
            throw new ValidationException("Maintenance Intervals are required");
        }

        if (!allOfTheIntervalsHaveAType(maintenancePlan.maintenanceIntervals)) {
            throw new ValidationException("All maintenance intervals are required to have a type");
        }

        if (theIntervalsAreDifferentFromTheSystem(maintenancePlan.maintenanceIntervals)) {
            throw new ValidationException("There must be the same maintenance intervals as defined by the system");
        }

        for (MaintenanceInterval maintenanceInterval : maintenancePlan.maintenanceIntervals) {
            throwValidationExceptionIfMonthsAreInvalid(maintenanceInterval.intervalType, "in-use", maintenanceInterval.inUseMonths);
            throwValidationExceptionIfMonthsAreInvalid(maintenanceInterval.intervalType, "mobility", maintenanceInterval.mobilityMonths);
            throwValidationExceptionIfMonthsAreInvalid(maintenanceInterval.intervalType, "stored", maintenanceInterval.storedMonths);
        }
    }

    private void throwValidationExceptionIfMonthsAreInvalid(EMaintenanceIntervalType intervalType, String monthsType, Integer months) {
        if (months != null && (months < 0 || months > 99)) {
            throw new ValidationException(intervalType.displayText + " " + monthsType + " months must be between 0 and 99");
        }
    }

    private boolean allOfTheIntervalsHaveAType(List<MaintenanceInterval> maintenanceIntervals) {
        boolean allOfTheIntervalsHaveAType = true;

        for (MaintenanceInterval maintenanceInterval : maintenanceIntervals) {
            allOfTheIntervalsHaveAType &= maintenanceInterval.intervalType != null;
        }

        return allOfTheIntervalsHaveAType;
    }

    private boolean theIntervalsAreDifferentFromTheSystem(List<MaintenanceInterval> maintenanceIntervals) {
        return maintenanceIntervals.size() != EMaintenanceIntervalType.values().length;
    }
}
