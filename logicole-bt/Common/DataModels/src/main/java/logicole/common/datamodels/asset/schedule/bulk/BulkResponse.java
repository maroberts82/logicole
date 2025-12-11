package logicole.common.datamodels.asset.schedule.bulk;

import logicole.common.datamodels.asset.schedule.Schedule;

import java.util.ArrayList;
import java.util.List;

public class BulkResponse {
    public List<Schedule> successfulItems = new ArrayList<>();
    public List<FailedItem> failedItems = new ArrayList<>();
}
