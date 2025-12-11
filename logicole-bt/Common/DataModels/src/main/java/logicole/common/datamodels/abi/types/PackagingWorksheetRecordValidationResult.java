package logicole.common.datamodels.abi.types;

import java.util.ArrayList;
import java.util.List;

public class PackagingWorksheetRecordValidationResult {
    public List<String> validationErrors;
    public PackagingWorksheetRecordType inputRecord;

    public PackagingWorksheetRecordValidationResult() {
        validationErrors = new ArrayList<>();
    }
}
