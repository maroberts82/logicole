package logicole.common.datamodels.abi.staging;

import java.util.ArrayList;
import java.util.List;

public class MoveRecordsResponse {
    public List<String> idsThatWereMoved;
    public List<String> idsThatWereNotMoved;
    public List<ABiCatalogRecordUpdate> aBiCatalogRecordUpdate;
    
    public MoveRecordsResponse() {
        idsThatWereMoved = new ArrayList<>();
        idsThatWereNotMoved = new ArrayList<>();
        aBiCatalogRecordUpdate = new ArrayList<>();
    }
}
