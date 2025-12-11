package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.DmlssServerRef;
import logicole.common.datamodels.product.SiteCatalogRecordRef;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

import javax.enterprise.concurrent.ManagedExecutorService;
import javax.enterprise.context.RequestScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CriticalItemInventoryPullRequest extends DmlssFunctionRequest {
    public CriticalItemInventoryPullRequest(RecurringFunction recurringFunction) {
        super(EDmlssFunctionDefinition.CRITICAL_ITEM_INVENTORY_PULL, recurringFunction);
    }
}
