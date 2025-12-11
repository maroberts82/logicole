package logicole.common.datamodels.abi.types;

import java.util.ArrayList;
import java.util.List;

public class PackagingWorksheetRecordParseResult {
    public PackagingWorksheetRecordType inputRecord;
    public List<String> validationErrors;

    public PackagingWorksheetRecordParseResult() {
        inputRecord = new PackagingWorksheetRecordType();
        validationErrors = new ArrayList<>();
    }
}
