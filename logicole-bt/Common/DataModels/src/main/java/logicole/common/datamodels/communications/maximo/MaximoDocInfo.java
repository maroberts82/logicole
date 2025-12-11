package logicole.common.datamodels.communications.maximo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaximoDocInfo {
    public String action;
    public String version;
    public Date timestamp;
    public String source;
    public String senderName;
    public String feedbackEmail;
    public String changeBy;
}
