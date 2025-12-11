package logicole.common.crossservice.sync;

import logicole.common.datamodels.ref.DataReferenceUpdate;

import java.io.IOException;

public interface ISyncProcessor {

    public void process(DataReferenceUpdate dataReferenceUpdate) throws IOException;
}
