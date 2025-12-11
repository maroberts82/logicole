package logicole.common.datamodels.abi.types;

public class BaseFileProcessingResult {
    public int totalInputRecords;
    public int totalRecordsUpdated;
    public int totalRecordsNotUpdated;
    public int totalRecordsRejected;

    public void updateCountersFromStatus(EProcessInputLineStatus status) {
        switch (status) {
            case Updated:
                totalRecordsUpdated++;
                break;
            case NotUpdated:
                totalRecordsNotUpdated++;
                break;
            case Rejected:
                totalRecordsRejected++;
                break;
            default:
                break;
        }
    }
}
