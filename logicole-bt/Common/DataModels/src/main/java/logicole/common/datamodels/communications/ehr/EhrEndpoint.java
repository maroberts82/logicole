package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrEndpoint extends PersistedEntity {
    public String id;
    public String name;
    public String description;
    public String distinguishedName;
    public Boolean isEnabled;
    public Boolean orderLineCommentIsEnabled;
    public WebServiceClientConfig poAckWebServiceClient;
    public WebServiceClientConfig changeNoticeWebServiceClient;
    public WebServiceClientConfig shipNoticeWebServiceClient;
    @LcJsonFormatDate
    public Date lastUpdatedDate;
    public String lastUpdatedBy;
}
