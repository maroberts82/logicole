package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommunicationsDmlssHost extends PersistedEntity {
    @LcJsonFormatDate
    public Date lastSuccessfulSqlConnection;
    @LcJsonFormatDate
    public Date lastSqlConnectionAttempt;
    @LcJsonFormatDate
    public Date lastSqlConnectionFailure;
    public String lastSqlFailureErrorMessage;
    @LcJsonFormatDate
    public Date lastSuccessfulHttpConnection;
    @LcJsonFormatDate
    public Date lastHttpConnectionAttempt;
    @LcJsonFormatDate
    public Date lastHttpConnectionFailure;
    public String lastHttpFailureErrorMessage;
    public DmlssHostRef dmlssHostRef;
}
