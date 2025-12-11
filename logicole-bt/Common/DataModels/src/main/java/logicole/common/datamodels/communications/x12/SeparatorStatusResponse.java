package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.HashMap;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SeparatorStatusResponse {
    public HashMap<String, String> x12DocumentBuffers;
    public HashMap<String, X12Document> x12Documents;
    public int separatorCount;
    public String x12DocumentType;
    public String inboundX12DocumentBaseName;

    public boolean getDocumentHasErrors() {
        return separatorCount < 0;
    }

    public boolean getEnvelopeContainsMultipleDocuments() {
        return x12DocumentBuffers.size() > 0;
    }

    public int getNumberOfDocuments() {
        return x12Documents.size();
    }
}
