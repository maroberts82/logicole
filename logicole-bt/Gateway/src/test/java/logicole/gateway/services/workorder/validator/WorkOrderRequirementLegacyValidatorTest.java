package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertEquals;
import static org.jgroups.util.Util.assertTrue;
import static org.junit.Assert.assertFalse;

@RunWith(MockitoJUnitRunner.class)
public class WorkOrderRequirementLegacyValidatorTest {

    @Spy
    private WorkOrderRequirementLegacyValidator spy;

    private WorkOrder workOrder;
    private Requirement requirement;

    private FacilityRef facilityRef1;
    private FacilityRef facilityRef2;

    private List<WorkOrder> otherWorkOrdersAssocWithThisRqmt;
    private List<Requirement> otherRqmtsAssocWithThisWO;

    @Before
    public void setup() {
        workOrder = new WorkOrder();
        workOrder.setId("60e4812e4a44a733a5484d5b");

        requirement = new Requirement();
        requirement.setId("60e4813da7f5a7d4c0e1a9a8");

        facilityRef1 = new FacilityRef();
        facilityRef1.id = "60e4806e5e6a42dc5b275ee6";

        facilityRef2 = new FacilityRef();
        facilityRef2.id = "60e48083f0294dce40b48d37";

        otherWorkOrdersAssocWithThisRqmt = new ArrayList<>();
        otherRqmtsAssocWithThisWO = new ArrayList<>();
    }

    @Test
    public void validateRequiredFieldsTest() {
        boolean exceptionThrownForNullSiteDodaac = false;
        try {
            spy.validateRequiredFields(null, 999, "ZZZ", 555);
        } catch (Exception e) {
            exceptionThrownForNullSiteDodaac = true;
        }
        assertTrue(exceptionThrownForNullSiteDodaac);

        boolean exceptionThrownForBlankSiteDodaac = false;
        try {
            spy.validateRequiredFields(" ", 999, "ZZZ", 555);
        } catch (Exception e) {
            exceptionThrownForBlankSiteDodaac = true;
        }
        assertTrue(exceptionThrownForBlankSiteDodaac);

        boolean exceptionThrownForBlankRequirementInfo = false;
        try {
            spy.validateRequiredFields("DODAAC", 999, " ", null);
        } catch (Exception e) {
            exceptionThrownForBlankRequirementInfo = true;
        }
        assertTrue(exceptionThrownForBlankRequirementInfo);

        boolean exceptionThrownForNullDmlssWorkRequestSerial = false;
        try {
            spy.validateRequiredFields("DODAAC", null, "ZZZ", 555);
        } catch (Exception e) {
            exceptionThrownForNullDmlssWorkRequestSerial = true;
        }
        assertTrue(exceptionThrownForNullDmlssWorkRequestSerial);

        boolean exceptionThrownForHappyPath1 = false;
        try {
            spy.validateRequiredFields("DODAAC", 999, "ZZZ", null);
        } catch (Exception e) {
            exceptionThrownForHappyPath1 = true;
        }
        assertFalse(exceptionThrownForHappyPath1);

        boolean exceptionThrownForHappyPath2 = false;
        try {
            spy.validateRequiredFields("DODAAC", 999, null, 555);
        } catch (Exception e) {
            exceptionThrownForHappyPath2 = true;
        }
        assertFalse(exceptionThrownForHappyPath2);

        boolean exceptionThrownForHappyPath3 = false;
        try {
            spy.validateRequiredFields("DODAAC", 999, "ZZZ", 555);
        } catch (Exception e) {
            exceptionThrownForHappyPath3 = true;
        }
        assertFalse(exceptionThrownForHappyPath3);
    }

    @Test
    public void validateFacilityRefsTest_bothNull() {
        boolean exceptionThrown = false;
        try {
            spy.validateFacilityAgreement(workOrder, requirement);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
    }

    @Test
    public void validateFacilityRefsTest_WORefNull() {
        boolean exceptionThrown = false;
        requirement.facilityRef = facilityRef2;
        try {
            spy.validateFacilityAgreement(workOrder, requirement);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
    }

    @Test
    public void validateFacilityRefsTest_RqmtRefNull() {
        boolean exceptionThrown = false;
        workOrder.facilityRef = facilityRef1;
        try {
            spy.validateFacilityAgreement(workOrder, requirement);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
    }

    @Test
    public void validateFacilityRefsTest_RefsDontAgree() {
        boolean exceptionThrown = false;
        workOrder.facilityRef = facilityRef1;
        requirement.facilityRef = facilityRef2;

        try {
            spy.validateFacilityAgreement(workOrder, requirement);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
    }

    @Test
    public void validateFacilityRefsTest_allGood() {
        boolean exceptionThrown = false;
        workOrder.facilityRef = facilityRef1;
        requirement.facilityRef = facilityRef1;

        try {
            spy.validateFacilityAgreement(workOrder, requirement);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
    }

    @Test
    public void determineScenarioTest() {
        String dmlssRequirementNumber = "ZZZ";
        Integer dmlssRequirementSerial = 999;

        assertEquals(
                WorkOrderRequirementLegacyValidator.EScenario.REQUIREMENT_CONVERTED_TO_WORK_REQUEST,
                spy.determineScenario(dmlssRequirementNumber, dmlssRequirementSerial));

        assertEquals(
                WorkOrderRequirementLegacyValidator.EScenario.REQUIREMENT_CONVERTED_TO_WORK_REQUEST,
                spy.determineScenario(null, dmlssRequirementSerial));

        assertEquals(
                WorkOrderRequirementLegacyValidator.EScenario.WORK_REQUEST_CONVERTED_TO_REQUIREMENT,
                spy.determineScenario(dmlssRequirementNumber, null));

        boolean exceptionThrownIfBothNull = false;
        try {
            WorkOrderRequirementLegacyValidator.EScenario eScenario = spy.determineScenario(
                    null, null);
        } catch (Exception e) {
            exceptionThrownIfBothNull = true;
        }

        assertTrue(exceptionThrownIfBothNull);
    }

    @Test
    public void determineAssociationTest_noAssociation() {
        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCIATION_NONE_FOUND, assoc);
    }

    @Test
    public void determineAssociationTest_sameAssociation1() {
        requirement.workOrderRef = workOrder.getRef();

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCIATION_FOUND_BUT_IS_THE_SAME, assoc);
    }

    @Test
    public void determineAssociationTest_sameAssociation2() {
        workOrder.requirementRef = (RequirementRef) requirement.getRef();

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCIATION_FOUND_BUT_IS_THE_SAME, assoc);
    }

    @Test
    public void determineAssociationTest_sameAssociation3() {
        workOrder.requirementRef = (RequirementRef) requirement.getRef();
        requirement.workOrderRef = workOrder.getRef();

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCIATION_FOUND_BUT_IS_THE_SAME, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation1() {
        workOrder.requirementRef = new RequirementRef();
        workOrder.requirementRef.id = "60e4c9317407e7b9a3a456ad";

        requirement.workOrderRef = workOrder.getRef();

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation2() {
        requirement.workOrderRef = new WorkOrderRef();
        requirement.workOrderRef.id = "60e4c9317407e7b9a3a456ad";

        workOrder.requirementRef = (RequirementRef) requirement.getRef();

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation3() {
        requirement.workOrderRef = workOrder.getRef();
        workOrder.requirementRef = (RequirementRef) requirement.getRef();

        WorkOrder otherWorkOrder = new WorkOrder();
        otherWorkOrder.setId("60e4ca08ba6e2829430ff589");

        otherWorkOrdersAssocWithThisRqmt.add(otherWorkOrder);

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation4() {
        requirement.workOrderRef = workOrder.getRef();
        workOrder.requirementRef = (RequirementRef) requirement.getRef();

        Requirement otherRequirement = new Requirement();
        otherRequirement.setId("60e4ca08ba6e2829430ff589");

        otherRqmtsAssocWithThisWO.add(otherRequirement);

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation5() {
        WorkOrder otherWorkOrder = new WorkOrder();
        otherWorkOrder.setId("60e4ca08ba6e2829430ff589");

        otherWorkOrdersAssocWithThisRqmt.add(otherWorkOrder);

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation6() {
        Requirement otherRequirement = new Requirement();
        otherRequirement.setId("60e4ca08ba6e2829430ff589");

        otherRqmtsAssocWithThisWO.add(otherRequirement);

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc
                = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

    @Test
    public void determineAssociationTest_differentAssociation7() {
        otherRqmtsAssocWithThisWO.add(requirement);

        Requirement otherRequirement = new Requirement();
        otherRequirement.setId("60e4ca08ba6e2829430ff589");
        otherRqmtsAssocWithThisWO.add(otherRequirement);

        WorkOrderRequirementLegacyValidator.EExistingAssociation assoc = spy.determinePreExistingAssociation(
                workOrder, requirement, otherWorkOrdersAssocWithThisRqmt, otherRqmtsAssocWithThisWO);

        assertEquals(
                WorkOrderRequirementLegacyValidator.EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT, assoc);
    }

}
