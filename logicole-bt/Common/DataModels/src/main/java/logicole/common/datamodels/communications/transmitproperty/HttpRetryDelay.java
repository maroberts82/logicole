package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HttpRetryDelay {
    public Long retryDelayMillis;
}
