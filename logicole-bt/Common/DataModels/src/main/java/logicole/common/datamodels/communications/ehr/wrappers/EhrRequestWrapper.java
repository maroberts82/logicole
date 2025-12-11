package logicole.common.datamodels.communications.ehr.wrappers;

import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.organization.DmlssHost;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EhrRequestWrapper {
    public EhrRequest request;
    public EhrRequestQueueRecord requestRecord;
    public List<DmlssHost> dmlssHosts;
    public Map<Integer, String> itemIds = new HashMap<>();
}

// This wrapper class is used by the DmlssConnectivityManagerMicroservic.
