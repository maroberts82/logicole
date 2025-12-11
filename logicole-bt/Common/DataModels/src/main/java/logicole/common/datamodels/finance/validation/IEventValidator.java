package logicole.common.datamodels.finance.validation;

import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;

import java.util.List;

public interface IEventValidator {

    void validate(RequestGroup requestGroup, FinanceItem item, List<String> errorMessages);

    EFinanceValidationType getValidationType();
}
