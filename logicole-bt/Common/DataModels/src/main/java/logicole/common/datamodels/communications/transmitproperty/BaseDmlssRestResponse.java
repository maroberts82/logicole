package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseDmlssRestResponse {
    public String dodaac;
    public String receivedDate;
    public String responseStatus;
    public String message;
    public String imageDataId;
    public String translationProcessCodeId;
    public String transmitProcessCodeId;
    @JsonFormat
    public Date responseReceivedDate;

}
