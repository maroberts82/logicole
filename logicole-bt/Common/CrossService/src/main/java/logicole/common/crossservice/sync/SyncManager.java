package logicole.common.crossservice.sync;

import logicole.common.datamodels.ref.DataReferenceUpdate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SyncManager {

    private Map<String, ISyncProcessor> map = new HashMap();

    public <T> void addProcessor(String name, ISyncProcessor processor) {
        map.put(name, processor);
    }

    public void process(DataReferenceUpdate dataReferenceUpdate) throws IOException {

        String name = dataReferenceUpdate.getRefObjectName();
        if (map.containsKey(name)) {
            ISyncProcessor processor = map.get(name);
            processor.process(dataReferenceUpdate);
        }

    }
}
