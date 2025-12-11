package logicole.common.datamodels.communications.webserviceclient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WebServiceClientConfig extends PersistedEntity {
    public String clientName;
    public String hostUrl;
    public String hostTestUrl;
    public Boolean enableIndicator = true;
    public Integer retries;
    public Integer connectionOpenTimeout;
    public Integer connectionSendTimeout;
    public Integer connectionReceiveTimeout;
    public Integer connectionCloseTimeout;
    public Date lastUpdatedDate;
    public String lastUpdatedBy;
    public String logLevel;
    public Integer logRetentionDays;
    public Boolean authorizedEnabled;
}
