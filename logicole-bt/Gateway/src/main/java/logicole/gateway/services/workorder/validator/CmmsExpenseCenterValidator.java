package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.CmmsExpenseCenter;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;

import java.util.List;
import java.util.Objects;

public final class CmmsExpenseCenterValidator {

    protected static final int FISCAL_YEAR_MIN = 1900;
    protected static final int FISCAL_YEAR_MAX = 9999;

    private CmmsExpenseCenterValidator() {
        // private to prevent direct instantiation
    }

    public static void validate(CmmsExpenseCenter cmmsExpenseCenter) {
        if (cmmsExpenseCenter == null) {
            throw new ValidationException("cmmsExpenseCenter cannot be null");
        }

        if (StringUtil.isBlankOrNull(cmmsExpenseCenter.expenseCenterId)) {
            throw new ValidationException("expenseCenterId is required");
        }

        if (StringUtil.isBlankOrNull(cmmsExpenseCenter.expenseCenterDescription)) {
            throw new ValidationException("expenseCenterDescription is required");
        }

        try {
            int fiscalYear = Integer.parseInt(cmmsExpenseCenter.fiscalYear);
            if (fiscalYear < FISCAL_YEAR_MIN || fiscalYear > FISCAL_YEAR_MAX) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            throw new ValidationException(String.format("fiscalYear '%s' is not a valid value", cmmsExpenseCenter.fiscalYear));
        }

        if (cmmsExpenseCenter.managedByNodeRef == null || StringUtil.isBlankOrNull(cmmsExpenseCenter.managedByNodeRef.id)) {
            throw new ValidationException("managedByNodeRef is required");
        }
    }

    public static void validateUnique(CmmsExpenseCenter cmmsExpenseCenter, List<CmmsExpenseCenter> expenseCentersToCheckAgainst) {
        if (cmmsExpenseCenter == null) {
            throw new ValidationException("cmmsExpenseCenter cannot be null");
        }

        if (expenseCentersToCheckAgainst != null) {
            boolean isDuplicateExpenseCenterFound = expenseCentersToCheckAgainst.stream()
                    .filter(expenseCenter -> !Objects.equals(cmmsExpenseCenter.getId(), expenseCenter.getId()))
                    .anyMatch(expenseCenter -> expenseCentersMatch(cmmsExpenseCenter, expenseCenter));
            if (isDuplicateExpenseCenterFound) {
                throw new ValidationException("cmmsExpenseCenter is not unique");
            }
        }
    }

    private static boolean expenseCentersMatch(CmmsExpenseCenter cmmsExpenseCenter1, CmmsExpenseCenter cmmsExpenseCenter2) {
        return Objects.equals(cmmsExpenseCenter1.expenseCenterId, cmmsExpenseCenter2.expenseCenterId) &&
                Objects.equals(cmmsExpenseCenter1.fiscalYear, cmmsExpenseCenter2.fiscalYear) &&
                Objects.equals(cmmsExpenseCenter1.managedByNodeRef, cmmsExpenseCenter2.managedByNodeRef);
    }
}
