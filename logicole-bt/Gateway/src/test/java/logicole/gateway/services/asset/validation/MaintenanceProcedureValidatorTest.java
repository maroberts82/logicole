package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.maintenance.procedure.EProcedureType;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceActionRef;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceCodeRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MaintenanceProcedureValidatorTest {

    public static final String TEST_STRING = "test";
    private MaintenanceProcedure maintenanceProcedure;
    private MaintenanceProcedureValidator maintenanceProcedureValidator;

    @Before
    public void setup() {
        maintenanceProcedureValidator = new MaintenanceProcedureValidator();
        maintenanceProcedure = new MaintenanceProcedure();
        maintenanceProcedure.procedureIdentifier = TEST_STRING;
        maintenanceProcedure.nomenclatureRef = new NomenclatureRef();
        maintenanceProcedure.nomenclatureRef.id = TEST_STRING;
        maintenanceProcedure.facilitySystemRef = new FacilitySystemRef();
        maintenanceProcedure.facilitySystemRef.id = TEST_STRING;
        maintenanceProcedure.facilitySubsystemRef = new FacilitySubsystemRef();
        maintenanceProcedure.facilitySubsystemRef.id = TEST_STRING;
        maintenanceProcedure.assemblyCategoryRef = new AssemblyCategoryRef();
        maintenanceProcedure.assemblyCategoryRef.id = TEST_STRING;
        maintenanceProcedure.frequencyRef = new FrequencyRef();
        maintenanceProcedure.frequencyRef.id = TEST_STRING;
        maintenanceProcedure.skillRef = new SkillRef();
        maintenanceProcedure.skillRef.id = TEST_STRING;
        maintenanceProcedure.procedureType = EProcedureType.REGULATORY_COMPLIANCE.displayText;
        maintenanceProcedure.estimatedLaborHours = 0.01f;
        maintenanceProcedure.estimatedMaterialCost = new MonetaryValue(0.0);
        maintenanceProcedure.itemRecipient = TEST_STRING;
        maintenanceProcedure.regulatoryComplianceSubject = TEST_STRING;
        maintenanceProcedure.regulatoryComplianceActionRef = new RegulatoryComplianceActionRef();
        maintenanceProcedure.regulatoryComplianceActionRef.name = TEST_STRING;
        maintenanceProcedure.regulatoryComplianceCodeRef = new RegulatoryComplianceCodeRef();
        maintenanceProcedure.regulatoryComplianceCodeRef.name = TEST_STRING;
    }

    private boolean validationThrowsException(MaintenanceProcedure maintenanceProcedure) {
        boolean exceptionThrown = false;
        try {
            maintenanceProcedureValidator.validate(maintenanceProcedure, false);
        } catch (ValidationException e) {
            exceptionThrown = true;
            System.out.println(e.getMessage());
        }
        return exceptionThrown;
    }

    @Test(expected = ValidationException.class)
    public void validateMaintenanceProcedureNullThrowsException() {
        maintenanceProcedure = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test
    public void validateMaintenanceProcedureNoException() {
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateNullProcedureIdentifierThrowsException() {
        maintenanceProcedure.procedureIdentifier = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateProcedureIdentifierExistsThrowsException() {
        maintenanceProcedureValidator.validate(maintenanceProcedure, true);
    }

    @Test(expected = ValidationException.class)
    public void validateNullNomenclatureNonRegComplianceThrowsException() {
        maintenanceProcedure.nomenclatureRef = null;
        maintenanceProcedure.procedureType = EProcedureType.PREVENTIVE.displayText;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateNullFrequencyThrowsException() {
        maintenanceProcedure.frequencyRef = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateNullSkillThrowsException() {
        maintenanceProcedure.skillRef = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateNullProcedureTypeThrowsException() {
        maintenanceProcedure.procedureType = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateOverMaxEstimatedLaborHoursThrowsException() {
        maintenanceProcedure.estimatedLaborHours =
                MaintenanceProcedureValidator.LABOR_HOURS_MAX + 1;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateOverMaxEstimatedMaterialCostThrowsException() {
        maintenanceProcedure.estimatedMaterialCost =
                new MonetaryValue(MaintenanceProcedureValidator.MATERIAL_COST_MAX + 1);
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateRegulatoryComplianceTypeWithNullItemRecipientThrowsException() {
        maintenanceProcedure.itemRecipient = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateRegulatoryComplianceTypeWithNullRegulatoryComplianceSubjectThrowsException() {
        maintenanceProcedure.regulatoryComplianceSubject = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateRegulatoryComplianceTypeWithNullRegulatoryComplianceActionThrowsException() {
        maintenanceProcedure.regulatoryComplianceActionRef = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateRegulatoryComplianceTypeWithNullRegulatoryComplianceCodeThrowsException() {
        maintenanceProcedure.regulatoryComplianceCodeRef = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test
    public void validateNonRegulatoryComplianceTypeNoException() {
        maintenanceProcedure.procedureType = EProcedureType.PREVENTIVE.displayText;
        maintenanceProcedure.itemRecipient = null;
        maintenanceProcedure.regulatoryComplianceSubject = null;
        maintenanceProcedure.regulatoryComplianceActionRef = null;
        maintenanceProcedure.regulatoryComplianceCodeRef = null;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test(expected = ValidationException.class)
    public void validateEstimatedLaborCostThrowsException() {
        maintenanceProcedure.estimatedLaborHours = 0.00f;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test
    public void validateEstimatedLaborCostThrowsNoException() {
        maintenanceProcedure.estimatedLaborHours = 0.01f;
        maintenanceProcedureValidator.validate(maintenanceProcedure, false);
    }

    @Test
    public void validateNomenclatureRef() {
        maintenanceProcedure.nomenclatureRef = null;

        // non-reg-compliance needs it
        maintenanceProcedure.procedureType = EProcedureType.PREVENTIVE.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        maintenanceProcedure.procedureType = EProcedureType.OPERATIONS_CHECK.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        // reg-compliance does not need it
        maintenanceProcedure.procedureType = EProcedureType.REGULATORY_COMPLIANCE.displayText;
        assertFalse(validationThrowsException(maintenanceProcedure));
    }

    @Test
    public void validateFacilitySystemRef() {
        maintenanceProcedure.facilitySystemRef = null;

        // non-reg-compliance needs it
        maintenanceProcedure.procedureType = EProcedureType.PREVENTIVE.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        maintenanceProcedure.procedureType = EProcedureType.OPERATIONS_CHECK.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        // reg-compliance does not need it
        maintenanceProcedure.procedureType = EProcedureType.REGULATORY_COMPLIANCE.displayText;
        assertFalse(validationThrowsException(maintenanceProcedure));
    }

    @Test
    public void validateFacilitySubsystemRef() {
        maintenanceProcedure.facilitySubsystemRef = null;

        // non-reg-compliance needs it
        maintenanceProcedure.procedureType = EProcedureType.PREVENTIVE.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        maintenanceProcedure.procedureType = EProcedureType.OPERATIONS_CHECK.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        // reg-compliance does not need it
        maintenanceProcedure.procedureType = EProcedureType.REGULATORY_COMPLIANCE.displayText;
        assertFalse(validationThrowsException(maintenanceProcedure));
    }

    @Test
    public void validateAssemblyCategoryRef() {
        maintenanceProcedure.assemblyCategoryRef = null;

        // non-reg-compliance needs it
        maintenanceProcedure.procedureType = EProcedureType.PREVENTIVE.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        maintenanceProcedure.procedureType = EProcedureType.OPERATIONS_CHECK.displayText;
        assertTrue(validationThrowsException(maintenanceProcedure));

        // reg-compliance does not need it
        maintenanceProcedure.procedureType = EProcedureType.REGULATORY_COMPLIANCE.displayText;
        assertFalse(validationThrowsException(maintenanceProcedure));
    }

}