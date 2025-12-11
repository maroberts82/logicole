package logicole.common.datamodels.dmlss;

import java.util.Set;

public class DmlssServerCriticalItemRequest {
    public DmlssServerRef dmlssServerRef;
    public Set<Integer> itemSerials;
    public int timeoutInMinutes;
}
