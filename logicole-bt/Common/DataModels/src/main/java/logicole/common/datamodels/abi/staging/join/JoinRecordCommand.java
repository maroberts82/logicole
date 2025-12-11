package logicole.common.datamodels.abi.staging.join;

import logicole.common.datamodels.abi.staging.AbiCatalogStaging;

import java.util.List;

public class JoinRecordCommand {
    public String mode;
    public List<String> childRecords;
    public AbiCatalogStaging masterRecord;
}
