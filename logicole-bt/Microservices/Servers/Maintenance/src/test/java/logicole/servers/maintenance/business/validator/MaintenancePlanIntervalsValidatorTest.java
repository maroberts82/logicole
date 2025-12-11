package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.EMaintenanceResponsibility;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

@RunWith(MockitoJUnitRunner.class)
public class MaintenancePlanIntervalsValidatorTest {

    @Spy
    private MaintenancePlanIntervalsValidator maintenancePlanIntervalsValidator;

    private MaintenancePlan maintenancePlan;

    private MaintenanceInterval inspection;
    private MaintenanceInterval calibration;
    private MaintenanceInterval preventativeMaintenance;
    private MaintenanceInterval scheduledPartsReplacement;

    @Before
    public void setUp() {
        maintenancePlan = new MaintenancePlan();
        maintenancePlan.nomenclatureRef = new NomenclatureRef();
        maintenancePlan.nomenclatureRef.id = "testId";
        maintenancePlan.maintenanceResponsibility = EMaintenanceResponsibility.CALIBRATION_LAB;
        maintenancePlan.maintenanceIntervals = new ArrayList<>();

        inspection = new MaintenanceInterval();
        inspection.intervalType = EMaintenanceIntervalType.INSPECTION;
        maintenancePlan.maintenanceIntervals.add(inspection);

        calibration = new MaintenanceInterval();
        calibration.intervalType = EMaintenanceIntervalType.CALIBRATION;
        maintenancePlan.maintenanceIntervals.add(calibration);

        preventativeMaintenance = new MaintenanceInterval();
        preventativeMaintenance.intervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        maintenancePlan.maintenanceIntervals.add(preventativeMaintenance);

        scheduledPartsReplacement = new MaintenanceInterval();
        scheduledPartsReplacement.intervalType = EMaintenanceIntervalType.SCHEDULED_PARTS_REPLACEMENT;
        maintenancePlan.maintenanceIntervals.add(scheduledPartsReplacement);
    }

    @Test
    public void validateSuccessful() {
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForNullMaintenancePlan() {
        maintenancePlanIntervalsValidator.validate(null);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForNullMaintenanceIntervals() {
        maintenancePlan.maintenanceIntervals = null;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForEmptyMaintenanceIntervals() {
        maintenancePlan.maintenanceIntervals = new ArrayList<>();
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForIntervalsThatDoNotMatchTheSystemDefinition() {
        maintenancePlan.maintenanceIntervals.remove(0);
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldRequireThatAllIntervalsHaveAnIntervalType() {
        inspection.intervalType = null;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForInUseMonthsToBeNegative() {
        inspection.inUseMonths = -1;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForMobilityMonthsToBeNegative() {
        inspection.mobilityMonths = -1;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForStoredMonthsToBeNegative() {
        inspection.storedMonths = -1;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForInUseMonthToExceed99() {
        inspection.inUseMonths = 100;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForMobilityMonthToExceed99() {
        inspection.mobilityMonths = 100;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForStoredMonthToExceed99() {
        inspection.storedMonths = 100;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test()
    public void shouldAllowForMonthIntervalsToBe0() {
        inspection.inUseMonths = 0;
        inspection.mobilityMonths = 0;
        inspection.storedMonths = 0;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    @Test()
    public void shouldAllowForMonthIntervalsToBeNull() {
        inspection.intervalType = EMaintenanceIntervalType.INSPECTION;
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }
}