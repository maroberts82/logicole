package logicole.common.datamodels.abi.wrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessGHXUploadWrapper {
    public String uploadedFileName;
    public String tempFileName;
    public String requestId;
    public String requestType;
}
