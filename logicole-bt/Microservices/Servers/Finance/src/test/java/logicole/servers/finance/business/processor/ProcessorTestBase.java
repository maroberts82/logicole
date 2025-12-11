package logicole.servers.finance.business.processor;

import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.general.logging.ILogger;
import org.mockito.Mock;

public class ProcessorTestBase {
    FinanceItem item;
    Balances bal;

    @Mock
    ILogger logger;

    public void setup() {
        item = new FinanceItem();
        item.catalog = new Catalog();
        bal = new Balances();
    }

}
