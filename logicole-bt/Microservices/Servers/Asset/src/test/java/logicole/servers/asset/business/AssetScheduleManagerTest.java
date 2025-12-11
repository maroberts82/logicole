package logicole.servers.asset.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleBusinessContact;
import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.asset.businesscontact.Services;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class AssetScheduleManagerTest {

    @InjectMocks
    private AssetScheduleManager assetScheduleManager;

    private ScheduleBusinessContact originalScheduleBusinessContact;
    private ScheduleBusinessContact newScheduleBusinessContact;

    @Before
    public void setUp() {
        originalScheduleBusinessContact = new ScheduleBusinessContact();
        originalScheduleBusinessContact.service = new Services();
        newScheduleBusinessContact = new ScheduleBusinessContact();
        newScheduleBusinessContact.service = new Services();
    }

    @Test
    public void laborRatesShouldBeDifferentWhenNewBusinessContactIsNotNull() {
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(10);
        boolean laborRateDifferent = assetScheduleManager.laborRateDifferent(null, newScheduleBusinessContact);
        assertTrue(laborRateDifferent);
    }

    @Test
    public void laborRatesShouldBeDifferentWhenDefaultLaborRatesAreDifferent() {
        originalScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(11);
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(10);
        boolean laborRateDifferent = assetScheduleManager.laborRateDifferent(originalScheduleBusinessContact, newScheduleBusinessContact);
        assertTrue(laborRateDifferent);
    }

    @Test
    public void laborRatesShouldBeDifferentWhenNewPersonnelIsAssigned() {
        originalScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(10);
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(10);
        newScheduleBusinessContact.personnel = new Personnel();
        newScheduleBusinessContact.personnel.laborRate = new MonetaryValue(11);
        boolean laborRateDifferent = assetScheduleManager.laborRateDifferent(originalScheduleBusinessContact, newScheduleBusinessContact);
        assertTrue(laborRateDifferent);
    }

    @Test
    public void laborRatesShouldBeDifferentWhenPersonnelIsUpdated() {
        originalScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(10);
        originalScheduleBusinessContact.personnel = new Personnel();
        originalScheduleBusinessContact.personnel.laborRate = new MonetaryValue(11);
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(10);
        newScheduleBusinessContact.personnel = new Personnel();
        newScheduleBusinessContact.personnel.laborRate = new MonetaryValue(12);
        boolean laborRateDifferent = assetScheduleManager.laborRateDifferent(originalScheduleBusinessContact, newScheduleBusinessContact);
        assertTrue(laborRateDifferent);
    }

    @Test
    public void estimatedLaborCostShouldBeZero() {
        Schedule schedule = new Schedule();
        schedule.maintenanceProcedureRef = new MaintenanceProcedureRef();
        schedule.maintenanceProcedureRef.estimatedLaborHours = 0.0f;
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(15);
        schedule.scheduleBusinessContact = newScheduleBusinessContact;
        schedule.assetRefs = new ArrayList<>(Arrays.asList(new AssetRef(), new AssetRef()));
        BigDecimal estimatedLaborCost = assetScheduleManager.getEstimatedLaborCost(schedule);
        assertEquals(0, estimatedLaborCost.doubleValue(), 0);
    }

    @Test
    public void estimatedLaborCostShouldBeFifteenHundred() {
        Schedule schedule = new Schedule();
        schedule.maintenanceProcedureRef = new MaintenanceProcedureRef();
        schedule.maintenanceProcedureRef.estimatedLaborHours = 50.0f;
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(15);
        schedule.scheduleBusinessContact = newScheduleBusinessContact;
        schedule.assetRefs = new ArrayList<>(Arrays.asList(new AssetRef(), new AssetRef()));
        BigDecimal estimatedLaborCost = assetScheduleManager.getEstimatedLaborCost(schedule);
        assertEquals(1500.0, estimatedLaborCost.doubleValue(), 0);
    }

    @Test
    public void estimatedMaterialCostShouldBeZero() {
        Schedule schedule = new Schedule();
        schedule.maintenanceProcedureRef = new MaintenanceProcedureRef();
        schedule.maintenanceProcedureRef.estimatedMaterialCost = new MonetaryValue(0);
        schedule.assetRefs = new ArrayList<>(Arrays.asList(new AssetRef(), new AssetRef()));
        BigDecimal estimatedMaterialCost = assetScheduleManager.getEstimatedMaterialCost(schedule);
        assertEquals(0, estimatedMaterialCost.doubleValue(), 0);
    }

    @Test
    public void estimatedMaterialCostShouldBeTwenty() {
        Schedule schedule = new Schedule();
        schedule.maintenanceProcedureRef = new MaintenanceProcedureRef();
        schedule.maintenanceProcedureRef.estimatedMaterialCost = new MonetaryValue(10);
        schedule.assetRefs = new ArrayList<>(Arrays.asList(new AssetRef(), new AssetRef()));
        BigDecimal estimatedMaterialCost = assetScheduleManager.getEstimatedMaterialCost(schedule);
        assertEquals(20, estimatedMaterialCost.doubleValue(), 0);
    }

    @Test
    public void calculateEstimatedCost() {
        Schedule schedule = new Schedule();
        schedule.maintenanceProcedureRef = new MaintenanceProcedureRef();
        schedule.maintenanceProcedureRef.estimatedMaterialCost = new MonetaryValue(10);
        schedule.maintenanceProcedureRef.estimatedLaborHours = 50.0f;
        newScheduleBusinessContact.service.defaultLaborRate = new MonetaryValue(15);
        schedule.scheduleBusinessContact = newScheduleBusinessContact;
        schedule.assetRefs = new ArrayList<>(Arrays.asList(new AssetRef(), new AssetRef()));
        assetScheduleManager.calculateEstimatedCost(schedule);
        assertEquals(1520, schedule.estimatedCost.getDoubleVal(), 0);
    }
}