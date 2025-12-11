package logicole.common.datamodels.workorder.bulk;

import java.util.ArrayList;
import java.util.List;

public class BulkResponse {
    public List<String> successfulItems = new ArrayList<>();
    public List<FailedItem> failedItems = new ArrayList<>();
}
