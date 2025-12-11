package logicole.common.datamodels.general;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class BulkUpdateResult {
    public List<String> succeedItems = new ArrayList<>();
    public List<FailedItem> failedItems = new ArrayList<>();
}
