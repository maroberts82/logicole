package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WebServiceClientConfig implements Serializable {
    public String webServiceClientName;
    public String webServiceHostUrl;
    public Boolean isEnabled = true;
    public Integer numRetries = 6;
    public Integer connectionTimeoutOpenSeconds = 60;
    public Integer connectionTimeoutSendSeconds = 60;
    public Integer connectionTimeoutReceiveSeconds = 60;
    public Integer connectionTimeoutCloseSeconds = 60;
    public Date lastUpdatedDate;
    public String lastUpdatedBy;
}
