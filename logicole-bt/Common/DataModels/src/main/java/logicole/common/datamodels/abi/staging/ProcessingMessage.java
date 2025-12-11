package logicole.common.datamodels.abi.staging;

public class ProcessingMessage {
    public String category;
    public String requestId;
    public String message;

    public ProcessingMessage() {}
    
    public ProcessingMessage(String category, String requestId, String message) {
        this.category = category;
        this.requestId = requestId;
        this.message = message;
    }
}
