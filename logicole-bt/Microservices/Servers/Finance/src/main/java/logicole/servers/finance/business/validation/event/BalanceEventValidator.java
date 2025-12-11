package logicole.servers.finance.business.validation.event;

import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.validation.EFinanceValidationType;
import logicole.common.datamodels.finance.validation.IEventValidator;
import logicole.common.general.logging.ILogger;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("balanceEventValidator")
public class BalanceEventValidator implements IEventValidator {

    @Inject
    private ILogger logger;

    @Override
    public void validate(RequestGroup requestGroup, FinanceItem item, List<String> errorMessages) {
        logger.warn("BalanceEventValidator called");
    }

    @Override
    public EFinanceValidationType getValidationType() {
        return EFinanceValidationType.GROUP;
    }
}
