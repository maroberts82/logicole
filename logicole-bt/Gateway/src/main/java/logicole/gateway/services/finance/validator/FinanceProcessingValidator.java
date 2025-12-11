package logicole.gateway.services.finance.validator;

import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.services.finance.FinanceValidationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FinanceProcessingValidator {

    @Inject
    FinanceValidationService financeValidationService;

    public List<String> validateRequest(CommonFinanceRequest commonFinanceRequest) {

        if (commonFinanceRequest == null || commonFinanceRequest.requestGroups.isEmpty()) {
            throw new ApplicationException("Finance request is incomplete");
        }

        List<String> errors = new ArrayList<>();
        errors.addAll(financeValidationService.validateRequest(commonFinanceRequest));
//        if (!errors.isEmpty()) {
//            throw new ApplicationException(String.join(",", errors));
//        }
        return errors;
    }

}
