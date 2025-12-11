package logicole.common.datamodels.abi.delta;

import java.io.Serializable;

public class DeltaRequest implements Serializable {
    public String requestId;
    public String requestType;
    public String deltaRecordId;

    public DeltaRequest() {

    }

    public DeltaRequest(String requestId, String requestType, String deltaRecordId) {
        this.requestId = requestId;
        this.requestType = requestType;
        this.deltaRecordId = deltaRecordId;
    }

    public static DeltaRequest create(String requestId, String requestType, String deltaRecordId) {
        return new DeltaRequest(requestId, requestType, deltaRecordId);
    }
}
