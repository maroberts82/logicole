package logicole.common.datamodels.abi.types;

import logicole.common.datamodels.abi.staging.AbiCatalogStaging;

import java.util.ArrayList;
import java.util.List;

public class StagingUploadValidationResult {
    public boolean recordCanBeUpdated;
    public List<String> messageList;
    public AbiCatalogStaging editRecord;

    public StagingUploadValidationResult() {
        messageList = new ArrayList<>();
    }
}
