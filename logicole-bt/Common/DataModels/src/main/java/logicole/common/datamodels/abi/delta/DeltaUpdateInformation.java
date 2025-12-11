package logicole.common.datamodels.abi.delta;

import logicole.common.datamodels.abi.staging.AbiCatalogStaging;

import java.util.ArrayList;
import java.util.List;

public class DeltaUpdateInformation {
    public AbiCatalogStaging stagingRecord;
    public DeltaRecord uploadedDeltaRecord;
    public DeltaRecord suggestedDeltaRecord;
    public boolean nullDeltaValuesWereOverridden;
    public List<String> deltaFieldsThatWereOverridden = new ArrayList<>();
    public List<String> deltaFieldsThatWereNull = new ArrayList<>();
}
