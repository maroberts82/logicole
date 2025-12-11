package logicole.gateway.services.dmlss;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CriticalItemInventoryPullServerProcessor extends DmlssServerFunctionProcessor{
    @Override
    public DmlssServerFunctionRequest executeSpecificFunctionality(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        CriticalItemInventoryPullServerRequest criticalItemInventoryPullServerRequest = (CriticalItemInventoryPullServerRequest) dmlssServerFunctionRequest;
        criticalItemInventoryPullServerRequest = dmlssService.getCriticalInventoryItemsFromDmlss(criticalItemInventoryPullServerRequest);
        criticalItemInventoryPullServerRequest = dmlssService.updateCriticalItemInventoryRecords(criticalItemInventoryPullServerRequest);
        return criticalItemInventoryPullServerRequest;
    }

}
