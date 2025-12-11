package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinanceDecision extends PersistedEntity {
    public String decisionCriteriaHash;
    public FinanceDecisionCriteria financeDecisionCriteria;
    public FinanceValidationRef validationRef;
    public List<String> actions = new ArrayList<>();
    public List<Integer> lineNumber = new ArrayList<>();
    public boolean allowActionAfterClosed;
    public boolean allowActionAfterExpired;
    public boolean allowActionAfterRetired;

    public List<String> getActions() {
        List<String> retVal;
        if (actions != null) {
            retVal = actions;
        } else {
            retVal = new ArrayList<>();
        }
        return retVal;
    }
}
