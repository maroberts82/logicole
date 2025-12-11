package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workorder.CmmsExpenseCenter;
import logicole.common.general.exception.ValidationException;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CmmsExpenseCenterValidatorTest {

    private CmmsExpenseCenter cmmsExpenseCenter;

    @Before
    public void init() {
        cmmsExpenseCenter = constructCmmsExpenseCenter("test-expense-center-id", "Test Expense Center Description",
                "2021", "12345", "Test Org", ",58d0581bdf121dce611b7170,",
                "123", true);
    }

    private CmmsExpenseCenter constructCmmsExpenseCenter(String expenseCenterId, String expenseCenterDescription, String fiscalYear,
                                                         String managedByNodeRefId, String managedByNodeRefName, String managedByNodeRefAncestry,
                                                         String managedByNodeIdentifier, boolean isDefault) {
        CmmsExpenseCenter newCmmsExpenseCenter = new CmmsExpenseCenter();
        newCmmsExpenseCenter._id = new ObjectId();
        newCmmsExpenseCenter.expenseCenterId = expenseCenterId;
        newCmmsExpenseCenter.expenseCenterDescription = expenseCenterDescription;
        newCmmsExpenseCenter.fiscalYear = fiscalYear;
        newCmmsExpenseCenter.managedByNodeRef = new OrganizationRef();
        newCmmsExpenseCenter.managedByNodeRef.id = managedByNodeRefId;
        newCmmsExpenseCenter.managedByNodeRef.name = managedByNodeRefName;
        newCmmsExpenseCenter.managedByNodeRef.ancestry = managedByNodeRefAncestry;
        newCmmsExpenseCenter.managedByNodeRef.nodeIdentifier = managedByNodeIdentifier;
        newCmmsExpenseCenter.isDefault = isDefault;
        return newCmmsExpenseCenter;
    }

    @Test(expected = ValidationException.class)
    public void validateNullCmmsExpenseCenterThrowsException() {
        cmmsExpenseCenter = null;
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNullCmmsExpenseCenterIdThrowsException() {
        cmmsExpenseCenter.expenseCenterId = null;
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateEmptyCmmsExpenseCenterIdThrowsException() {
        cmmsExpenseCenter.expenseCenterId = " ";
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNullCmmsExpenseCenterDescriptionThrowsException() {
        cmmsExpenseCenter.expenseCenterDescription = null;
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateEmptyCmmsExpenseCenterDescriptionThrowsException() {
        cmmsExpenseCenter.expenseCenterDescription = " ";
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNullCmmsExpenseCenterManagedByThrowsException() {
        cmmsExpenseCenter.managedByNodeRef = null;
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNullCmmsExpenseCenterManagedByIdThrowsException() {
        cmmsExpenseCenter.managedByNodeRef.id = null;
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNullCmmsExpenseCenterFiscalYearThrowsException() {
        cmmsExpenseCenter.fiscalYear = null;
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNonNumberCmmsExpenseCenterFiscalYearThrowsException() {
        cmmsExpenseCenter.fiscalYear = "test";
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateLessThanMinCmmsExpenseCenterFiscalYearThrowsException() {
        cmmsExpenseCenter.fiscalYear = Integer.toString(CmmsExpenseCenterValidator.FISCAL_YEAR_MIN - 1);
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateGreaterThanMaxCmmsExpenseCenterFiscalYearThrowsException() {
        cmmsExpenseCenter.fiscalYear = Integer.toString(CmmsExpenseCenterValidator.FISCAL_YEAR_MAX + 1);
        CmmsExpenseCenterValidator.validate(cmmsExpenseCenter);
    }

    @Test(expected = ValidationException.class)
    public void validateNonUniqueCmmsExpenseCenterThrowsException() {
        List<CmmsExpenseCenter> cmmsExpenseCenterList = new ArrayList<>(2);
        cmmsExpenseCenterList.add(cmmsExpenseCenter);
        cmmsExpenseCenterList.add(constructCmmsExpenseCenter("test-expense-center-id", "Test Expense Center Description",
                "2021", "12345", "Test Org", ",58d0581bdf121dce611b7170,",
                "123", true));
        CmmsExpenseCenterValidator.validateUnique(cmmsExpenseCenter, cmmsExpenseCenterList);
    }

    @Test
    public void validateCmmsExpenseCenterSameIdDifferentFiscalYearDoesNotThrowException() {
        List<CmmsExpenseCenter> cmmsExpenseCenterList = new ArrayList<>(2);
        cmmsExpenseCenterList.add(cmmsExpenseCenter);
        cmmsExpenseCenterList.add(constructCmmsExpenseCenter("test-expense-center-id", "Test Expense Center Description",
                "2022", "12345", "Test Inst", ",58d0581bdf121dce611b7170,",
                "123", true));
        CmmsExpenseCenterValidator.validateUnique(cmmsExpenseCenter, cmmsExpenseCenterList);
    }

    @Test
    public void validateCmmsExpenseCenterSameIdDifferentManagedByDoesNotThrowException() {
        List<CmmsExpenseCenter> cmmsExpenseCenterList = new ArrayList<>(2);
        cmmsExpenseCenterList.add(cmmsExpenseCenter);
        cmmsExpenseCenterList.add(constructCmmsExpenseCenter("test-expense-center-id", "Test Expense Center Description",
                "2021", "54321", "Test Inst 2", ",58d0581bdf121dce611b7160,",
                "543", true));
        CmmsExpenseCenterValidator.validateUnique(cmmsExpenseCenter, cmmsExpenseCenterList);
    }

}