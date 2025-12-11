package logicole.common.datamodels.abi.staging;

import java.util.ArrayList;
import java.util.List;

public class StagingRequest {
    public String requestId;
    public String parentRequestId;
    public String requestType;
    public List<String> argumentList;

    public StagingRequest() {
        argumentList = new ArrayList<>();
    }

    public StagingRequest(String requestId, String requestType) {
        this();
        this.requestId = requestId;
        this.requestType = requestType;
    }

    public StagingRequest(String requestId, String requestType, List<String> argumentList) {
        this(requestId, requestType);
        this.argumentList.addAll(argumentList);
    }

    public static StagingRequest create(String requestId, String requestType) {
        return new StagingRequest(requestId, requestType);
    }

    public static StagingRequest create(String requestId, String requestType, List<String> argumentList) {
        return new StagingRequest(requestId, requestType, argumentList);
    }

    public static StagingRequest create(String requestId, String parentRequestId, String requestType, List<String> argumentList) {
        StagingRequest request = new StagingRequest(requestId, requestType, argumentList);
        request.parentRequestId = parentRequestId;
        return request;
    }
}
