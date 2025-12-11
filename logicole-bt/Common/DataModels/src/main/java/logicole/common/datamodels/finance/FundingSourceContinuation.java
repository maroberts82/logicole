package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingSourceContinuation extends PersistedEntity {
    public String authorizationId;
    public Date endDate;
    public String status;
    public String type;
    public Date createdDate;
    public String createdBy;
}