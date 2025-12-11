package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssInventoryRecord;
import logicole.common.datamodels.dmlss.DmlssServerRef;
import logicole.common.datamodels.product.SiteCatalogRecordRef;

import javax.enterprise.concurrent.ManagedExecutorService;
import java.util.*;

public class CriticalItemInventoryPullServerRequest extends DmlssServerFunctionRequest {
    public List<SiteCatalogRecordRef> siteCatalogRecords;
    public List<DmlssInventoryRecord> dmlssInventoryRecords = new ArrayList<>();

    CriticalItemInventoryPullServerRequest(DmlssServerRef dmlssServerRef, CriticalItemInventoryPullRequest criticalItemInventoryPullRequest, List<SiteCatalogRecordRef> siteCatalogRecords) {
        super(dmlssServerRef, criticalItemInventoryPullRequest);

        this.siteCatalogRecords = siteCatalogRecords;
    }
}
