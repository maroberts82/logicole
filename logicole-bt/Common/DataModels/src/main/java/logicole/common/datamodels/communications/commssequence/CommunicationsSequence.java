package logicole.common.datamodels.communications.commssequence;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommunicationsSequence extends PersistedEntity {
    public String sequenceName;
    public Long sequence;
    public Date modifiedDate;
}
