package logicole.common.datamodels.abi.staging.join;

import logicole.common.datamodels.abi.staging.AbiCatalogStaging;

import java.util.ArrayList;
import java.util.List;

public class JoinStagingRecordsState {
    public List<AbiCatalogStaging> joinCandidates;
    public int preferredRecordIndex;
    public AbiCatalogStaging masterRecord;
    
    public JoinStagingRecordsState() {
        joinCandidates = new ArrayList<>();
    }
}
