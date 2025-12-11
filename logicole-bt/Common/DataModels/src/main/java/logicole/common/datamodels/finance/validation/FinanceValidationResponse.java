package logicole.common.datamodels.finance.validation;

import java.util.ArrayList;
import java.util.List;

public class FinanceValidationResponse {
    public List<String> errors = new ArrayList<>();
    public List<String> warnings = new ArrayList<>();
    public boolean isResetChildTargets = false;
}
