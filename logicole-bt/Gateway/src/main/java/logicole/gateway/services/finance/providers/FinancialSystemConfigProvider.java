package logicole.gateway.services.finance.providers;

import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.general.exception.FatalProcessingException;
import logicole.gateway.services.finance.FinanceAdminService;
import logicole.gateway.services.organization.IOrgProvider;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;

@ApplicationScoped
@Named("financialSystemConfigProvider")
public class FinancialSystemConfigProvider implements IOrgProvider {

    @Inject
    private FinanceAdminService financeAdminService;

    @Override
    public FinancialSystem provide(List<String> parameters) {
        FinancialSystem config = null;
        if (parameters.isEmpty()) {
            throw new FatalProcessingException("Wrong number of parameters passed");
        } else {
            String financialSystemId = parameters.get(0);
            config = financeAdminService.getFinancialSystemById(financialSystemId);
        }

        return config;
    }
}